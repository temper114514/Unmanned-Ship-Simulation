package com.ruoyi.common.constant;

/**
 * 巡防业务常量
 */
public final class PatrolConstants
{
    private PatrolConstants()
    {
    }

    public static final String DEVICE_STATUS_NORMAL = "normal";

    public static final String DEVICE_STATUS_REPAIR = "repair";

    public static final String DEVICE_STATUS_OFFLINE = "offline";

    public static final String DEVICE_STATUS_TASKING = "tasking";

    public static final String DEVICE_STATUS_SCRAPPED = "scrapped";

    public static final String TASK_STATUS_PENDING = "pending";

    public static final String TASK_STATUS_RUNNING = "running";

    public static final String TASK_STATUS_COMPLETED = "completed";

    public static final String TASK_STATUS_CANCELLED = "cancelled";

    public static final String DEFAULT_RESULT_SUMMARY = "本次巡防任务正常完成，无异常情况";

    public static final String DEFAULT_RESULT_FINDINGS = "";

    public static final String DEFAULT_RESULT_ACTIONS_TAKEN = "";
}
