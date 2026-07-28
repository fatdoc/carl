<template>
  <div v-if="pageflag" style="overflow:hidden;width: 100%;height:250px;font-size:12px;line-height:24px;">
    <vue-seamless-scroll :data="deviceLogList" :class-option="defaultOption">
      <div style="display:flex;margin-bottom:10px;border-bottom:2px dashed #23cdd8;color:#bbb;" v-for="(item, i) in deviceLogList" :key="i">
        <span style="width:50px;color:#23cdd8;font-size:16px;line-height:48px;font-weight:bolder;">{{ i + 1 }}</span>
        <div style="display:flex;flex-wrap: wrap;">
          <div style="width:120px;">
            <span>记录ID：</span>
            <span style="color:#23cdd8">{{ item.recordId }}</span>
          </div>
          <div style="width:140px;">
            <span>空气温度：</span>
            <span style="color:#fff;">{{ item.airTemperature }}</span>
          </div>
          <div style="width:120px;">
            <span>空气湿度：</span>
            <span style="color:#fff;">{{ item.airHumidity }}</span>
          </div>
          <div style="width:140px;">
            <span>土壤温度：</span>
            <span style="color:#fff;">{{ item.soilTemperature }}</span>
          </div>
          <div style="width:120px;">
            <span>土壤湿度：</span>
            <span style="color:#fff;">{{ item.soilHumidity }}</span>
          </div>
          <div style="width:140px;">
            <span>光照强度：</span>
            <span style="color:#fff;">{{ item.lightLux || item.lightIntensity }}</span>
          </div>
          <div style="width:120px;">
            <span>二氧化碳：</span>
            <span style="color:#fff;">{{ item.airCo2 || item.co2 }}</span>
          </div>
          <div style="width:120px;">
            <span>土壤PH：</span>
            <span style="color:#fff;">{{ item.soilPh }}</span>
          </div>
        </div>
      </div>
    </vue-seamless-scroll>
  </div>

  <Reacquire v-else @onclick="refresh" style="line-height:200px;color:#23cdd8;margin-left:210px;">
    重新获取
  </Reacquire>
  </template>

<script>
import vueSeamlessScroll from "vue-seamless-scroll";

export default {
  name: "RightBottom",
  components: { vueSeamlessScroll },
  props: ["list"],
  data() {
    return {
      deviceLogList: [],
      pageflag: true,
      defaultOption: {
        step: 2,
        limitMoveNum: 4,
        hoverStop: true,
        singleHeight: 280,
        openWatch: true,
        waitTime: 3000,
      },
    };
  },
  created() {
    this.updateLogs();
  },
  watch: {
    list: {
      handler() {
        this.updateLogs();
      },
      deep: true,
    },
  },
  methods: {
    updateLogs() {
      if (!this.list || this.list.length === 0) {
        this.pageflag = false;
        this.deviceLogList = [];
        return;
      }
      this.pageflag = true;
      this.deviceLogList = this.list.slice(-50).map((i) => ({
        recordId: i.recordId,
        airTemperature: i.airTemperature,
        airHumidity: i.airHumidity,
        soilTemperature: i.soilTemperature,
        soilHumidity: i.soilHumidity,
        lightLux: i.lightLux || i.lightIntensity,
        airCo2: i.airCo2 || i.co2,
        soilPh: i.soilPh,
      }));
    },
    refresh() {
      this.updateLogs();
    },
  },
};
</script>



