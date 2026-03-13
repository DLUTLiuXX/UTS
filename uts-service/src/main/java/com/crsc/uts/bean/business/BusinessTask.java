package com.crsc.uts.bean.business;

import com.crsc.uts.bean.mp.StoragePosition;
import com.crsc.uts.entity.UtsTask;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenliangming
 * @description 主体业务流程数据
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BusinessTask {
    private BusinessTaskStep taskStep;
    private UtsTask utsTask;
    // 任务执行详情
    private List<String> detail = new ArrayList<>();

    // 分配给本次任务的上舱列表
    private List<StoragePosition> storages = new ArrayList<>();

    // 大车应携带的货仓数量
    private Integer needStorageCount = 1;

    // 送货仓到大车的数量-实时数据
    private Integer putStorageOnNum = 0;
    private Integer putStorageOnFinishNum = 0;

    // 从大车上取货仓的数量-实时数据
    private Integer takeStorageDownNum = 0;
    private Integer takeStorageDownFinishNum = 0;

    // 移动平台订单ID
    private String mpOrderId;

    // 上一次货物投递时间，用于计时
    private Long lastDeliverTime = -1L;

    private int targetLockerCount = 0;

    private int goodsCount = 0;
}
