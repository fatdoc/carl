<template>
  <div style="display: flex">
    <dv-active-ring-chart :config="config" style="width: 250px; height: 250px" />
    <div style="font-size: 14px; margin-top: 80px; line-height: 10px; margin-left: -20px">
      <div style="margin-bottom: 20px; color: #23cdd8">
        平均光照强度：
        <span style="color: #fff">{{ avgLight }}</span>
        <dv-decoration-3 style="width: 200px; height: 20px; margin-top: 5px" />
      </div>
      <div style="margin-bottom: 20px; color: #23cdd8">
        平均二氧化碳：
        <span style="color: #fff">{{ avgCo2 }}</span>
        <dv-decoration-3 style="width: 200px; height: 20px; margin-top: 5px" />
      </div>
    </div>
  </div>
  </template>

<script>
export default {
  name: "RightCenter",
  props: ["list"],
  data() {
    return {
      config: {},
      avgLight: 0,
      avgCo2: 0,
    };
  },
  created() {
    this.updateConfig();
  },
  watch: {
    list: {
      handler() {
        this.updateConfig();
      },
      deep: true,
    },
  },
  methods: {
    updateConfig() {
      if (!this.list || this.list.length === 0) return;
      const lightArr = this.list.map((i) => i.lightLux || i.lightIntensity || 0);
      const co2Arr = this.list.map((i) => i.airCo2 || i.co2 || 0);
      const avg = (arr) => (arr.length ? Math.round(arr.reduce((a, b) => a + (Number(b) || 0), 0) / arr.length) : 0);
      this.avgLight = avg(lightArr);
      this.avgCo2 = avg(co2Arr);
      this.config = {
        data: [
          { name: "平均光照强度(Lux)", value: this.avgLight },
          { name: "平均二氧化碳(ppm)", value: this.avgCo2 },
        ],
        color: ["#67e0e3", "#ffdb5c"],
        showValue: true,
      };
    },
  },
};
</script>



