package com.ruoyi.system.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.system.domain.PatrolResult;
import com.ruoyi.system.mapper.PatrolResultMapper;
import com.ruoyi.system.service.IPatrolResultService;

/**
 * 巡防结果服务实现
 */
@Service
public class PatrolResultServiceImpl implements IPatrolResultService
{
    @Autowired
    private PatrolResultMapper patrolResultMapper;

    @Value("${patrol.ai.yolo.url:http://127.0.0.1:8008/detect}")
    private String yoloDetectUrl;

    @Value("${patrol.ai.yolo.timeout:60000}")
    private int yoloTimeout;

    @Value("${patrol.ai.image-library.path:}")
    private String imageLibraryPath;

    @Override
    public PatrolResult selectPatrolResultById(Long resultId)
    {
        PatrolResult patrolResult = patrolResultMapper.selectPatrolResultById(resultId);
        if (patrolResult != null && StringUtils.isBlank(patrolResult.getExecutorDisplayName()))
        {
            patrolResult.setExecutorDisplayName(patrolResult.getExecutorName());
        }
        return patrolResult;
    }

    @Override
    public List<PatrolResult> selectPatrolResultList(PatrolResult patrolResult)
    {
        return patrolResultMapper.selectPatrolResultList(patrolResult);
    }

    @Override
    public List<PatrolResult> selectRecentPatrolResultList(int limit)
    {
        return patrolResultMapper.selectRecentPatrolResultList(limit);
    }

    @Override
    public int updatePatrolResult(PatrolResult patrolResult)
    {
        if (patrolResult == null || patrolResult.getResultId() == null)
        {
            throw new ServiceException("请选择要维护的巡防结果");
        }
        PatrolResult dbResult = patrolResultMapper.selectPatrolResultById(patrolResult.getResultId());
        if (dbResult == null)
        {
            throw new ServiceException("巡防结果不存在");
        }
        if (StringUtils.isBlank(patrolResult.getPatrolSummary()))
        {
            throw new ServiceException("巡防概述不能为空");
        }
        if (StringUtils.length(patrolResult.getPatrolSummary()) > 1000)
        {
            throw new ServiceException("巡防概述不能超过1000个字符");
        }
        if (StringUtils.length(patrolResult.getFindings()) > 2000)
        {
            throw new ServiceException("发现情况不能超过2000个字符");
        }
        if (StringUtils.length(patrolResult.getActionsTaken()) > 2000)
        {
            throw new ServiceException("处理情况不能超过2000个字符");
        }
        if (StringUtils.length(patrolResult.getRemark()) > 500)
        {
            throw new ServiceException("备注信息不能超过500个字符");
        }

        PatrolResult updateResult = new PatrolResult();
        updateResult.setResultId(patrolResult.getResultId());
        updateResult.setPatrolSummary(StringUtils.trim(patrolResult.getPatrolSummary()));
        updateResult.setFindings(StringUtils.defaultString(patrolResult.getFindings()));
        updateResult.setActionsTaken(StringUtils.defaultString(patrolResult.getActionsTaken()));
        updateResult.setRemark(StringUtils.defaultString(patrolResult.getRemark()));
        updateResult.setUpdateBy(SecurityUtils.getUsername());
        updateResult.setUpdateTime(DateUtils.getNowDate());
        return patrolResultMapper.updatePatrolResult(updateResult);
    }

    @Override
    public int deletePatrolResultByIds(Long[] resultIds)
    {
        if (resultIds == null || resultIds.length == 0)
        {
            throw new ServiceException("请选择要删除的巡防结果");
        }
        for (Long resultId : resultIds)
        {
            if (resultId == null || patrolResultMapper.selectPatrolResultById(resultId) == null)
            {
                throw new ServiceException("巡防结果不存在或已删除");
            }
        }
        return patrolResultMapper.deletePatrolResultByIds(resultIds);
    }

    @Override
    public PatrolResult recognizePatrolResult(Long resultId, MultipartFile imageFile)
    {
        PatrolResult patrolResult = patrolResultMapper.selectPatrolResultById(resultId);
        if (patrolResult == null)
        {
            throw new ServiceException("巡防结果不存在");
        }

        JSONObject oldAiData = parseAiRecognitionJson(patrolResult.getAiRecognitionJson());
        RecognitionImage recognitionImage = prepareRecognitionImage(patrolResult, imageFile, oldAiData);
        JSONObject yoloResult = callYoloService(recognitionImage);
        patrolResult.setAiRecognitionJson(buildYoloRecognitionJson(patrolResult, recognitionImage.getImageUrl(), yoloResult));
        patrolResult.setUpdateBy(SecurityUtils.getUsername());
        patrolResult.setUpdateTime(DateUtils.getNowDate());
        patrolResultMapper.updatePatrolResult(patrolResult);
        return patrolResultMapper.selectPatrolResultById(resultId);
    }

    private RecognitionImage prepareRecognitionImage(PatrolResult patrolResult, MultipartFile imageFile, JSONObject oldAiData)
    {
        if (imageFile != null && !imageFile.isEmpty())
        {
            try
            {
                byte[] imageBytes = imageFile.getBytes();
                String imageUrl = FileUploadUtils.upload(RuoYiConfig.getUploadPath() + "/patrol-result", imageFile,
                        MimeTypeUtils.IMAGE_EXTENSION, true);
                return new RecognitionImage(imageBytes, safeFileName(imageFile), imageFile.getContentType(),
                        imageUrl);
            }
            catch (Exception e)
            {
                throw new ServiceException("巡防图片保存失败：" + e.getMessage());
            }
        }

        Optional<RecognitionImage> libraryImage = selectLibraryImage(patrolResult);
        if (libraryImage.isPresent())
        {
            return libraryImage.get();
        }

        String imageUrl = oldAiData.getString("imageUrl");
        if (StringUtils.isBlank(imageUrl))
        {
            throw new ServiceException("图片库暂无可用巡防图片，请放入图片或手动上传后再进行YOLO识别");
        }
        try
        {
            return new RecognitionImage(readProfileImageBytes(imageUrl), "patrol-result.jpg", "image/jpeg", imageUrl);
        }
        catch (IOException e)
        {
            throw new ServiceException("巡防图片读取失败，请重新上传图片");
        }
    }

    private Optional<RecognitionImage> selectLibraryImage(PatrolResult patrolResult)
    {
        Path libraryRoot = getImageLibraryRoot();
        List<Path> candidateDirs = new ArrayList<>();
        if (patrolResult.getTaskId() != null)
        {
            candidateDirs.add(libraryRoot.resolve("tasks").resolve(String.valueOf(patrolResult.getTaskId())));
        }
        if (patrolResult.getRouteId() != null)
        {
            candidateDirs.add(libraryRoot.resolve("routes").resolve(String.valueOf(patrolResult.getRouteId())));
        }
        candidateDirs.add(libraryRoot.resolve("default"));

        for (Path dir : candidateDirs)
        {
            List<Path> images = listLibraryImages(dir);
            if (!images.isEmpty())
            {
                Path imagePath = images.get(ThreadLocalRandom.current().nextInt(images.size()));
                return Optional.of(readLibraryImage(imagePath));
            }
        }
        return Optional.empty();
    }

    private Path getImageLibraryRoot()
    {
        if (StringUtils.isNotBlank(imageLibraryPath))
        {
            return Paths.get(imageLibraryPath).toAbsolutePath().normalize();
        }
        return Paths.get(RuoYiConfig.getProfile(), "patrol-library").toAbsolutePath().normalize();
    }

    private List<Path> listLibraryImages(Path dir)
    {
        if (!Files.isDirectory(dir))
        {
            return new ArrayList<>();
        }
        try (java.util.stream.Stream<Path> stream = Files.list(dir))
        {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(this::isSupportedImage)
                    .toList();
        }
        catch (IOException e)
        {
            return new ArrayList<>();
        }
    }

    private boolean isSupportedImage(Path path)
    {
        String fileName = path.getFileName().toString().toLowerCase();
        return fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".png")
                || fileName.endsWith(".bmp") || fileName.endsWith(".gif");
    }

    private RecognitionImage readLibraryImage(Path imagePath)
    {
        try
        {
            byte[] bytes = Files.readAllBytes(imagePath);
            String contentType = StringUtils.defaultIfBlank(Files.probeContentType(imagePath), "image/jpeg");
            String imageUrl = saveLibraryImageCopy(bytes, imagePath);
            return new RecognitionImage(bytes, imagePath.getFileName().toString(), contentType, imageUrl);
        }
        catch (IOException e)
        {
            throw new ServiceException("图片库巡防图片读取失败：" + imagePath.getFileName());
        }
    }

    private String saveLibraryImageCopy(byte[] bytes, Path sourcePath) throws IOException
    {
        String extension = extensionOf(sourcePath.getFileName().toString());
        String relativeDir = "upload/patrol-result/library/" + DateUtils.datePath();
        Path targetDir = Paths.get(RuoYiConfig.getProfile(), relativeDir).toAbsolutePath().normalize();
        Files.createDirectories(targetDir);
        String fileName = IdUtils.fastSimpleUUID() + extension;
        Files.write(targetDir.resolve(fileName), bytes);
        return Constants.RESOURCE_PREFIX + "/" + relativeDir.replace("\\", "/") + "/" + fileName;
    }

    private String extensionOf(String fileName)
    {
        int index = fileName.lastIndexOf('.');
        if (index < 0)
        {
            return ".jpg";
        }
        return fileName.substring(index).toLowerCase();
    }

    private byte[] readProfileImageBytes(String imageUrl) throws IOException
    {
        if (!StringUtils.startsWith(imageUrl, Constants.RESOURCE_PREFIX + "/"))
        {
            throw new IOException("unsupported image path");
        }
        String resourcePath = imageUrl.substring(Constants.RESOURCE_PREFIX.length()).replace("/", java.io.File.separator);
        Path profilePath = Paths.get(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
        Path imagePath = profilePath.resolve(resourcePath.substring(1)).normalize();
        if (!imagePath.startsWith(profilePath))
        {
            throw new IOException("invalid image path");
        }
        return Files.readAllBytes(imagePath);
    }

    private JSONObject callYoloService(RecognitionImage recognitionImage)
    {
        String boundary = "----RuoYiPatrolYolo" + IdUtils.fastSimpleUUID();
        byte[] multipartBody = buildMultipartBody(boundary, recognitionImage);
        HttpRequest request = HttpRequest.newBuilder(URI.create(yoloDetectUrl))
                .version(HttpClient.Version.HTTP_1_1)
                .timeout(Duration.ofMillis(yoloTimeout))
                .header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody))
                .build();
        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofMillis(yoloTimeout))
                .build();
        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300)
            {
                throw new ServiceException("本地YOLO识别失败：" + response.body());
            }
            return JSON.parseObject(response.body());
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("本地YOLO识别服务不可用，请先启动 yolo-service：" + e.getMessage());
        }
    }

    private byte[] buildMultipartBody(String boundary, RecognitionImage recognitionImage)
    {
        String contentType = StringUtils.defaultIfBlank(recognitionImage.getContentType(), "application/octet-stream");
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + recognitionImage.getFileName() + "\"\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n";
        String footer = "\r\n--" + boundary + "--\r\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.writeBytes(header.getBytes(StandardCharsets.UTF_8));
        output.writeBytes(recognitionImage.getBytes());
        output.writeBytes(footer.getBytes(StandardCharsets.UTF_8));
        return output.toByteArray();
    }

    private String buildYoloRecognitionJson(PatrolResult patrolResult, String imageUrl, JSONObject yoloResult)
    {
        JSONArray boxes = new JSONArray();
        JSONArray detectedBoxes = yoloResult.getJSONArray("boxes");
        if (detectedBoxes != null)
        {
            for (int i = 0; i < detectedBoxes.size(); i++)
            {
                JSONObject source = detectedBoxes.getJSONObject(i);
                JSONObject box = new JSONObject();
                box.put("x", source.getDoubleValue("x"));
                box.put("y", source.getDoubleValue("y"));
                box.put("width", source.getDoubleValue("width"));
                box.put("height", source.getDoubleValue("height"));
                box.put("label", localizeLabel(source.getString("label")));
                box.put("rawLabel", source.getString("label"));
                box.put("score", source.getDoubleValue("score"));
                box.put("color", colorForIndex(i));
                boxes.add(box);
            }
        }

        JSONObject scene = new JSONObject();
        scene.put("title", patrolResult.getTaskName());
        scene.put("imageUrl", imageUrl);
        scene.put("boxes", boxes);
        scene.put("model", yoloResult.getString("model"));
        scene.put("imageWidth", yoloResult.getInteger("imageWidth"));
        scene.put("imageHeight", yoloResult.getInteger("imageHeight"));
        scene.put("summary", boxes.isEmpty() ? "YOLO未识别到目标" : "YOLO识别到" + boxes.size() + "个目标");
        scene.put("generatedAt", DateUtils.getTime());
        scene.put("source", "local-yolo");
        return scene.toJSONString();
    }

    private JSONObject parseAiRecognitionJson(String aiRecognitionJson)
    {
        if (StringUtils.isBlank(aiRecognitionJson))
        {
            return new JSONObject();
        }
        try
        {
            return JSON.parseObject(aiRecognitionJson);
        }
        catch (Exception e)
        {
            return new JSONObject();
        }
    }

    private String safeFileName(MultipartFile imageFile)
    {
        return StringUtils.defaultIfBlank(imageFile.getOriginalFilename(), "patrol-result.jpg")
                .replace("\"", "");
    }

    private String localizeLabel(String label)
    {
        if ("boat".equalsIgnoreCase(label))
        {
            return "船只";
        }
        if ("person".equalsIgnoreCase(label))
        {
            return "人员";
        }
        if ("bottle".equalsIgnoreCase(label))
        {
            return "瓶类漂浮物";
        }
        return StringUtils.defaultIfBlank(label, "目标");
    }

    private String colorForIndex(int index)
    {
        String[] colors = { "#f56c6c", "#e6a23c", "#409eff", "#67c23a", "#909399" };
        return colors[index % colors.length];
    }

    private static class RecognitionImage
    {
        private final byte[] bytes;

        private final String fileName;

        private final String contentType;

        private final String imageUrl;

        RecognitionImage(byte[] bytes, String fileName, String contentType, String imageUrl)
        {
            this.bytes = bytes;
            this.fileName = fileName;
            this.contentType = contentType;
            this.imageUrl = imageUrl;
        }

        byte[] getBytes()
        {
            return bytes;
        }

        String getFileName()
        {
            return fileName;
        }

        String getContentType()
        {
            return contentType;
        }

        String getImageUrl()
        {
            return imageUrl;
        }
    }
}
