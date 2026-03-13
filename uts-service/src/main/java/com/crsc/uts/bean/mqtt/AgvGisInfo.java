package com.crsc.uts.bean.mqtt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author chenliangming
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AgvGisInfo {
    private String capacityResourceObjectId;  // 根据示例新增的顶层字段
    public AgvGisInfo.Data data;          // 关键：将嵌套对象映射为内部类实例

    @lombok.Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class Data {
        private String dateTime;
        private Double altitude;
        private Double globalX;
        private Double globalY;
        private Integer mapMode;
        private Double latitude;
        private String siteName;
        private String vehicleCode;
        private Integer msgId;
        private Double azimuth;
        private Double speed;
        private MapInfo mapInfo;
        private Double gridX;
        private Double gridY;
        private LocalPose localPose;
        private Integer zone;
        private Boolean positionValid;
        private String mapName;
        private Double longitude;

        @lombok.Data
        @AllArgsConstructor
        @NoArgsConstructor
        @ToString
        public static class MapInfo {
            private GridInfo gridInfo;
            private String createTime;
            private Integer regionId;
            private Integer zone;
            private String name;
            private String id;
            private String type;
            private String uint;
            private String floor;
            private String building;

            @lombok.Data
            @AllArgsConstructor
            @NoArgsConstructor
            @ToString
            public static class GridInfo {
                private Integer gridHeight;
                private Double originX;
                private Double originY;
                private Integer gridWidth;
                private Double resolution;
            }
        }

        @lombok.Data
        @AllArgsConstructor
        @NoArgsConstructor
        @ToString
        public static class LocalPose {
            private String dateTime;
            private DrCoor drCoor;
            private DrAngle drAngle;

            @lombok.Data
            @AllArgsConstructor
            @NoArgsConstructor
            @ToString
            public static class DrCoor {
                private Double x;
                private Double y;
                private Double z;
            }

            @lombok.Data
            @AllArgsConstructor
            @NoArgsConstructor
            @ToString
            public static class DrAngle {
                private Double roll;
                private Double pitch;
                private Double yaw;
            }
        }
    }

}
