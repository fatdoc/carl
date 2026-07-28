package cn.iocoder.yudao.module.social.controller.admin.screen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "总部大屏 - 汇总数据")
@Data
public class ScreenDashboardRespVO {

    @Schema(description = "统计日期")
    private String statDate;

    @Schema(description = "筛选区域，全部时为「全国」")
    private String region;

    @Schema(description = "汇总指标")
    private Summary summary;

    @Schema(description = "区域业绩排名")
    private List<RegionRank> regionRanks;

    @Schema(description = "预警门店（未达标）")
    private List<StoreItem> warningStores;

    @Schema(description = "门店明细")
    private List<StoreItem> storeList;

    @Schema(description = "地图点位")
    private List<MapPoint> mapPoints;

    @Data
    public static class Summary {
        private Long totalRevenue;
        private Long revenueTarget;
        private Double revenueRate;
        private Double videoCompletionRate;
        private Integer videoTargetPerStore;
        private Integer totalStores;
        private Integer revenueQualifiedStores;
        private Integer videoQualifiedStores;
        private Integer revenueUnqualifiedCount;
        private Integer videoUnqualifiedCount;
        private Integer bothUnqualifiedCount;
    }

    @Data
    public static class RegionRank {
        private String region;
        private Long revenue;
        private Long revenueTarget;
        private Double revenueRate;
        private Double videoCompletionRate;
        private Integer storeCount;
    }

    @Data
    public static class StoreItem {
        private Long id;
        private String name;
        private String city;
        private String region;
        private Long revenue;
        private Long revenueTarget;
        private Double revenueRate;
        private Boolean revenueQualified;
        private Integer videoPublished;
        private Integer videoTarget;
        private Integer videoGap;
        private Double videoCompletionRate;
        private Boolean videoQualified;
        private String manager;
        private Double lng;
        private Double lat;
    }

    @Data
    public static class MapPoint {
        private String name;
        private String city;
        private Double value;
        private Double lng;
        private Double lat;
        private Boolean videoQualified;
        private Boolean revenueQualified;
    }

}
