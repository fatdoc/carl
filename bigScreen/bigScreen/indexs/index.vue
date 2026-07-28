<template>
<div class="contents">
    <div class="contetn_left">
        <div class="pagetab">
            <dv-decoration-12 style="width:30px;height:30px;" />
            <div class="item">实时监测数据</div>
        </div>
        <ItemWrap class="contetn_left-top contetn_lr-item" title="设备总览">
            <LeftTop :list="jkxxList" v-if="jkxxList.length !== 0" />

        </ItemWrap>
        <ItemWrap class="contetn_left-center contetn_lr-item" title="环境指标概览">
            <LeftCenter :list="jkxxList" v-if="jkxxList.length !== 0" />
        </ItemWrap>
        <ItemWrap class="contetn_left-bottom contetn_lr-item" title="温度时序" style="padding: 0 10px 16px 10px">
            <LeftBottom :list="jkxxList" v-if="jkxxList.length !== 0" />
        </ItemWrap>
    </div>
    <div class="contetn_center">
        <CenterMap class="contetn_center_top" />
        <ItemWrap class="contetn_center-bottom" title="服务器信息">
            <CenterBottom />
        </ItemWrap>
    </div>
    <div class="contetn_right">
        <ItemWrap class="contetn_left-bottom contetn_lr-item" title="湿度时序">
            <RightTop :list="jkxxList" v-if="jkxxList.length !== 0" />
        </ItemWrap>
        <ItemWrap class="contetn_left-bottom contetn_lr-item" title="光照与CO₂" style="padding: 0 10px 16px 10px">
            <RightCenter :list="jkxxList" v-if="jkxxList.length !== 0" />
        </ItemWrap>
        <ItemWrap class="contetn_left-bottom contetn_lr-item" title="最新记录">
            <RightBottom :list="jkxxList" v-if="jkxxList.length !== 0" />
        </ItemWrap>
    </div>
</div>
</template>

<script>
import LeftTop from './left-top.vue'
import LeftCenter from "./left-center.vue";
import LeftBottom from "./left-bottom.vue";
import CenterMap from "./center-map.vue";
import CenterBottom from "./center-bottom.vue";
import RightTop from "./right-top.vue";
import RightCenter from "./right-center.vue";
import RightBottom from "./right-bottom.vue";
import { listRecord } from "@/api/system/record";

export default {
    components: {
        LeftTop,
        LeftCenter,
        LeftBottom,
        CenterMap,
        RightTop,
        RightCenter,
        RightBottom,
        CenterBottom,
    },
    data() {
        return {
            queryParams: {
                pageNum: 1,
                pageSize: 100,
            },
            jkxxList: [],
            refreshTimer: null,
            refreshInterval: 2000,
        };
    },
    filters: {
        numsFilter(msg) {
            return msg || 0;
        },
    },
    created() {
        this.getList();
    },

    mounted() {
        this.startAutoRefresh();
    },
    beforeDestroy() {
        this.stopAutoRefresh();
    },
    methods: {
        getList() {
            listRecord(this.queryParams).then(response => {
                if (response && response.rows) {
                    this.jkxxList = response.rows;
                }
            }).catch(() => {});
        },
        startAutoRefresh() {
            this.refreshTimer = setInterval(() => {
                this.getList();
            }, this.refreshInterval);
        },
        stopAutoRefresh() {
            if (this.refreshTimer) {
                clearInterval(this.refreshTimer);
                this.refreshTimer = null;
            }
        },
    },
};
</script>

<style lang="scss" scoped>
// 内容
.contents {

    .contetn_left,
    .contetn_right {
        width: 500px;
        box-sizing: border-box;
        // padding: 16px 0;
    }

    .contetn_center {
        width: 800px;
    }

    //左右两侧 三个块
    .contetn_lr-item {
        height: 310px;
    }

    .contetn_center_top {
        width: 100%;
    }

    // 中间
    .contetn_center {
        display: flex;
        flex-direction: column;
        justify-content: space-around;
    }

    .contetn_center-bottom {
        height: 255px;
    }

    //左边 右边 结构一样
    .contetn_left,
    .contetn_right {
        display: flex;
        flex-direction: column;
        justify-content: space-around;
        position: relative;

    }
}

@keyframes rotating {
    0% {
        -webkit-transform: rotate(0) scale(1);
        transform: rotate(0) scale(1);
    }

    50% {
        -webkit-transform: rotate(180deg) scale(1.1);
        transform: rotate(180deg) scale(1.1);
    }

    100% {
        -webkit-transform: rotate(360deg) scale(1);
        transform: rotate(360deg) scale(1);
    }
}
</style>
