package com.crsc.uts.bean.business;

public enum BusinessTaskStep {

    STEP_1("1.移动平台前往接驳点"),
    STEP_2("2.移动平台到达接驳点，控制升降机下降"),
    STEP_3("3.升降机下降到位，按次序调度底盘送上舱到移动平台挂载"),
    STEP_4("4.调度底盘送上舱到移动平台挂载完成，创建配送任务，调度底盘归位"),
    STEP_5("5.底盘配送任务开始，控制升降机上升"),
    STEP_6("6.升降机上升完成，移动平台前往门外"),
    STEP_7("7.移动平台到达门外，控制升降机下降"),
    STEP_7_1("7.1 升降机下降完成，等待投递"),
    STEP_7_2("7.2 货物投递完成，控制升降机上升"),
    STEP_8("8.升降机上升完成，移动平台前往接驳点"),
    STEP_9("9.移动平台到达接驳点，控制升降机下降"),
    STEP_10("10.升降机下降到位，按次序调度底盘从移动平台接取上舱"),
    STEP_11("11.调度底盘从移动平台接取上舱完成，控制升降机上升"),
//    STEP_12("12.升降机上升到位，移动平台前往充电桩"),
    STEP_13("12.降机上升到位，移动平台在接驳点待命，任务结束"),
    ;
    private String desc;

    BusinessTaskStep(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
