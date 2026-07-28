<template>
  <div ref="statsChart" style="height: 240px; margin: 20px 0 40px 0"></div>
  </template>

<script>
export default {
  name: "LeftCenter",
  props: ["list"],
  data() {
    return {
      chart: null,
    };
  },
  mounted() {
    this.chart = this.$echarts.init(this.$refs.statsChart);
    this.draw();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    if (this.chart) this.chart.dispose();
  },
  watch: {
    list: {
      handler() {
        this.draw();
      },
      deep: true,
    },
  },
  methods: {
    latest() {
      if (!this.list || this.list.length === 0) return {};
      return this.list[this.list.length - 1] || {};
    },
    draw() {
      const cur = this.latest();
      if (!cur || Object.keys(cur).length === 0) return;
      const option = {
        title: {
          text: "环境指标概览",
          left: 10,
          top: 10,
          textStyle: { color: "#fff", fontSize: 16 },
        },
        series: [
          {
            type: "gauge",
            radius: "45%",
            center: ["25%", "55%"],
            detail: { formatter: "{value}°C", color: "#fff" },
            title: { show: true, color: "#67e0e3", fontSize: 12, offsetCenter: [0, "-30%"], text: "土壤温度" },
            data: [{ value: cur.soilTemperature || 0 }],
          },
          {
            type: "gauge",
            radius: "45%",
            center: ["75%", "55%"],
            detail: { formatter: "{value}%", color: "#fff" },
            title: { show: true, color: "#67e0e3", fontSize: 12, offsetCenter: [0, "-30%"], text: "空气湿度" },
            data: [{ value: cur.airHumidity || 0 }],
          },
        ],
      };
      this.chart.setOption(option);
    },
    handleResize() {
      this.chart && this.chart.resize();
    },
  },
};
</script>



