package com.crsc.uts.bean.mqtt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author chenliangming
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MissionState {

    private String capacityResourceObjectId;     //运力资源对象Id
    private VehicleState.Data data;              // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private Double   pointCount;      //时间
        private Double   currentPointIndex;     //开始时间
        private station  endStation;    //终点位置
        private String   startTime;    //途经点个数
        private String   vehicleCode;     //事件类型：ASSIGNE-指派、CANCEL-取消

    }


    public static class station {
        private int	    parkRange;      //停靠范围
        private List    positionTypes;  //停靠点位置类型：0-WGS84、1-GAUSS
        private Double	latitude;       //维度
        private String	searchMode;     //搜路类型
        private Double	azimuth;        //航向
        private String	type;           //类型
        private String	uint;           //单元数
        private Double	gaussX;         //单位：厘米
        private String	building;       //楼栋数
        private Double	gaussY;         //单位：厘米
        private int	    internalId;
        private int	    regionId;        //楼层Id
        private String	stationName;     //停靠点名称
        private String	floor;           //层数
        private String	stationId;       //停靠点Id
        private Double	longitude;       //经度
        private int	    associationId;   //关联id:目前用于关联路网
    }



}