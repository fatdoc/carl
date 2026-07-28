package cn.iocoder.yudao.module.social.service.screen;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.social.controller.admin.screen.vo.ScreenDashboardRespVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 总部大屏 Mock 数据服务（演示用，后续对接 SaaS 收银与社媒巡检）
 */
@Service
public class ScreenDashboardServiceImpl implements ScreenDashboardService {

    private static final int VIDEO_DAILY_TARGET = 3;

    private static final List<MockStore> MOCK_STORES = Arrays.asList(
            store(1, "卡尔男士·上海徐汇店", "上海", "华东", 42800, 50000, 2, 121.44, 31.19, "张店长"),
            store(2, "卡尔男士·上海静安店", "上海", "华东", 51200, 50000, 3, 121.45, 31.23, "李店长"),
            store(3, "卡尔男士·杭州西湖店", "杭州", "华东", 38600, 45000, 1, 120.15, 30.28, "王店长"),
            store(4, "卡尔男士·南京新街口店", "南京", "华东", 46800, 48000, 3, 118.78, 32.04, "赵店长"),
            store(5, "卡尔男士·苏州工业园店", "苏州", "华东", 55200, 52000, 3, 120.72, 31.32, "陈店长"),
            store(6, "卡尔男士·北京朝阳店", "北京", "华北", 49800, 55000, 2, 116.46, 39.92, "刘店长"),
            store(7, "卡尔男士·北京海淀店", "北京", "华北", 61200, 55000, 3, 116.31, 39.98, "周店长"),
            store(8, "卡尔男士·天津滨江道店", "天津", "华北", 33400, 42000, 0, 117.20, 39.13, "孙店长"),
            store(9, "卡尔男士·广州天河店", "广州", "华南", 58900, 56000, 3, 113.33, 23.13, "黄店长"),
            store(10, "卡尔男士·深圳福田店", "深圳", "华南", 63500, 60000, 2, 114.05, 22.54, "吴店长"),
            store(11, "卡尔男士·深圳南山店", "深圳", "华南", 57100, 60000, 3, 113.93, 22.53, "郑店长"),
            store(12, "卡尔男士·成都春熙路店", "成都", "西南", 44600, 48000, 1, 104.08, 30.66, "何店长"),
            store(13, "卡尔男士·重庆解放碑店", "重庆", "西南", 41200, 46000, 2, 106.58, 29.56, "罗店长"),
            store(14, "卡尔男士·武汉江汉路店", "武汉", "华中", 39800, 45000, 3, 114.30, 30.58, "梁店长"),
            store(15, "卡尔男士·长沙五一广场店", "长沙", "华中", 36500, 43000, 0, 112.98, 28.19, "谢店长"),
            store(16, "卡尔男士·西安钟楼店", "西安", "西北", 35200, 40000, 2, 108.95, 34.26, "唐店长"),
            store(17, "卡尔男士·郑州二七店", "郑州", "华中", 31800, 40000, 1, 113.67, 34.75, "冯店长"),
            store(18, "卡尔男士·厦门思明店", "厦门", "华南", 47600, 48000, 3, 118.09, 24.48, "蔡店长"),
            store(19, "卡尔男士·青岛万象城店", "青岛", "华北", 44100, 46000, 2, 120.38, 36.07, "许店长"),
            store(20, "卡尔男士·合肥银泰店", "合肥", "华东", 32900, 42000, 1, 117.28, 31.86, "邓店长")
    );

    @Override
    public ScreenDashboardRespVO getDashboard(String region, String date) {
        String statDate = StrUtil.blankToDefault(date, LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        String filterRegion = StrUtil.blankToDefault(region, "全国");

        List<ScreenDashboardRespVO.StoreItem> stores = MOCK_STORES.stream()
                .filter(s -> "全国".equals(filterRegion) || filterRegion.equals(s.region))
                .map(this::toStoreItem)
                .collect(Collectors.toList());

        ScreenDashboardRespVO resp = new ScreenDashboardRespVO();
        resp.setStatDate(statDate);
        resp.setRegion(filterRegion);
        resp.setSummary(buildSummary(stores));
        resp.setRegionRanks(buildRegionRanks(filterRegion));
        resp.setStoreList(stores);

        List<ScreenDashboardRespVO.StoreItem> warnings = stores.stream()
                .filter(s -> !Boolean.TRUE.equals(s.getRevenueQualified()) || !Boolean.TRUE.equals(s.getVideoQualified()))
                .sorted(Comparator
                        .comparing((ScreenDashboardRespVO.StoreItem s) -> !Boolean.TRUE.equals(s.getVideoQualified()))
                        .thenComparing(s -> !Boolean.TRUE.equals(s.getRevenueQualified()))
                        .reversed())
                .collect(Collectors.toList());
        resp.setWarningStores(warnings);
        resp.setMapPoints(buildMapPoints(stores));
        return resp;
    }

    private ScreenDashboardRespVO.Summary buildSummary(List<ScreenDashboardRespVO.StoreItem> stores) {
        long totalRevenue = stores.stream().mapToLong(ScreenDashboardRespVO.StoreItem::getRevenue).sum();
        long revenueTarget = stores.stream().mapToLong(ScreenDashboardRespVO.StoreItem::getRevenueTarget).sum();
        int revenueQualified = (int) stores.stream().filter(s -> Boolean.TRUE.equals(s.getRevenueQualified())).count();
        int videoQualified = (int) stores.stream().filter(s -> Boolean.TRUE.equals(s.getVideoQualified())).count();
        int bothUnqualified = (int) stores.stream()
                .filter(s -> !Boolean.TRUE.equals(s.getRevenueQualified()) && !Boolean.TRUE.equals(s.getVideoQualified()))
                .count();
        double videoRate = stores.stream().mapToDouble(ScreenDashboardRespVO.StoreItem::getVideoCompletionRate).average().orElse(0);

        ScreenDashboardRespVO.Summary summary = new ScreenDashboardRespVO.Summary();
        summary.setTotalRevenue(totalRevenue);
        summary.setRevenueTarget(revenueTarget);
        summary.setRevenueRate(round(totalRevenue * 100.0 / revenueTarget));
        summary.setVideoCompletionRate(round(videoRate));
        summary.setVideoTargetPerStore(VIDEO_DAILY_TARGET);
        summary.setTotalStores(stores.size());
        summary.setRevenueQualifiedStores(revenueQualified);
        summary.setVideoQualifiedStores(videoQualified);
        summary.setRevenueUnqualifiedCount(stores.size() - revenueQualified);
        summary.setVideoUnqualifiedCount(stores.size() - videoQualified);
        summary.setBothUnqualifiedCount(bothUnqualified);
        return summary;
    }

    private List<ScreenDashboardRespVO.RegionRank> buildRegionRanks(String filterRegion) {
        List<ScreenDashboardRespVO.RegionRank> ranks = new ArrayList<>();
        MOCK_STORES.stream().collect(Collectors.groupingBy(s -> s.region)).forEach((region, list) -> {
            if (!"全国".equals(filterRegion) && !filterRegion.equals(region)) {
                return;
            }
            long revenue = list.stream().mapToLong(s -> s.revenue).sum();
            long target = list.stream().mapToLong(s -> s.revenueTarget).sum();
            double videoRate = list.stream()
                    .mapToDouble(s -> s.videoPublished * 100.0 / VIDEO_DAILY_TARGET)
                    .average().orElse(0);
            ScreenDashboardRespVO.RegionRank rank = new ScreenDashboardRespVO.RegionRank();
            rank.setRegion(region);
            rank.setRevenue(revenue);
            rank.setRevenueTarget(target);
            rank.setRevenueRate(round(revenue * 100.0 / target));
            rank.setVideoCompletionRate(round(videoRate));
            rank.setStoreCount(list.size());
            ranks.add(rank);
        });
        ranks.sort(Comparator.comparing(ScreenDashboardRespVO.RegionRank::getRevenue).reversed());
        return ranks;
    }

    private List<ScreenDashboardRespVO.MapPoint> buildMapPoints(List<ScreenDashboardRespVO.StoreItem> stores) {
        return stores.stream().map(s -> {
            ScreenDashboardRespVO.MapPoint p = new ScreenDashboardRespVO.MapPoint();
            p.setName(s.getName());
            p.setCity(s.getCity());
            p.setValue(s.getRevenue().doubleValue());
            p.setLng(s.getLng());
            p.setLat(s.getLat());
            p.setVideoQualified(s.getVideoQualified());
            p.setRevenueQualified(s.getRevenueQualified());
            return p;
        }).collect(Collectors.toList());
    }

    private ScreenDashboardRespVO.StoreItem toStoreItem(MockStore s) {
        double revenueRate = round(s.revenue * 100.0 / s.revenueTarget);
        double videoRate = round(s.videoPublished * 100.0 / VIDEO_DAILY_TARGET);
        int gap = Math.max(VIDEO_DAILY_TARGET - s.videoPublished, 0);

        ScreenDashboardRespVO.StoreItem item = new ScreenDashboardRespVO.StoreItem();
        item.setId(s.id);
        item.setName(s.name);
        item.setCity(s.city);
        item.setRegion(s.region);
        item.setRevenue(s.revenue);
        item.setRevenueTarget(s.revenueTarget);
        item.setRevenueRate(revenueRate);
        item.setRevenueQualified(s.revenue >= s.revenueTarget);
        item.setVideoPublished(s.videoPublished);
        item.setVideoTarget(VIDEO_DAILY_TARGET);
        item.setVideoGap(gap);
        item.setVideoCompletionRate(videoRate);
        item.setVideoQualified(s.videoPublished >= VIDEO_DAILY_TARGET);
        item.setManager(s.manager);
        item.setLng(s.lng);
        item.setLat(s.lat);
        return item;
    }

    private static MockStore store(long id, String name, String city, String region,
                                   long revenue, long target, int videoPublished,
                                   double lng, double lat, String manager) {
        return new MockStore(id, name, city, region, revenue, target, videoPublished, lng, lat, manager);
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private static class MockStore {
        private final long id;
        private final String name;
        private final String city;
        private final String region;
        private final long revenue;
        private final long revenueTarget;
        private final int videoPublished;
        private final double lng;
        private final double lat;
        private final String manager;

        private MockStore(long id, String name, String city, String region, long revenue, long revenueTarget,
                          int videoPublished, double lng, double lat, String manager) {
            this.id = id;
            this.name = name;
            this.city = city;
            this.region = region;
            this.revenue = revenue;
            this.revenueTarget = revenueTarget;
            this.videoPublished = videoPublished;
            this.lng = lng;
            this.lat = lat;
            this.manager = manager;
        }
    }

}
