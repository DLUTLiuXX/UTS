package com.crsc.uts.bean.mp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author fangwei
 * @description
 */
@Data
@ToString
public class TaskChart {
     /**
     * 图表数据项
     */


     @Data
     @AllArgsConstructor
     @NoArgsConstructor
     @ToString
     public static class ChartItem {
         private String name;
         private Integer value;
     }
     
     private List<ChartItem> largeVehicle;
     private List<ChartItem> smallVehicle;

}
