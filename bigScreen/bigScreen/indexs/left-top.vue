<template>
  <div id="leftTopChart" style="width: 100%; height: 100%" ref="leftTop"></div>
  </template>

<script>
import * as echarts from "echarts";

export default {
  name: "LeftTop",
  props: ["list"],
  data() {
    return {
      chartInstance: null,
    };
  },
  mounted() {
    this.chartInstance = echarts.init(this.$refs.leftTop);
    this.renderChart();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    if (this.chartInstance) {
      this.chartInstance.dispose();
    }
  },
  watch: {
    list: {
      handler() {
        this.renderChart();
      },
      deep: true,
    },
  },
  methods: {
    renderChart() {
      if (!this.list || this.list.length === 0) return;
      const option = {
        title: {
          text: "温度趋势分析",
          top: 10,
          left: 10,
          textStyle: {
            color: "#ffffff",
            fontSize: 16,
          },
        },
        tooltip: { trigger: "axis" },
        grid: {
          left: "5%",
          right: "5%",
          top: "20%",
          bottom: "10%",
          containLabel: true,
        },
        legend: {
          bottom: "0%",
          textStyle: { color: "#ffffff", fontSize: 14 },
        },
        xAxis: {
          type: "category",
          axisLabel: { color: "#ffffff" },
          splitLine: { show: false },
          data: this.list.map((item) => item.recordId),
        },
        yAxis: {
          type: "value",
          name: "温度",
          nameLocation: "middle",
          nameTextStyle: { color: "#ffffff" },
          axisLabel: { color: "#ffffff" },
        },
        series: [
          {
            name: "土壤温度",
            data: this.list.map((item) => item.soilTemperature),
            type: "line",
            smooth: true,
          },
          {
            name: "空气温度",
            data: this.list.map((item) => item.airTemperature),
            type: "line",
            smooth: true,
          },
        ],
      };
      this.chartInstance.setOption(option);
    },
    handleResize() {
      this.chartInstance && this.chartInstance.resize();
    },
  },
};
</script>



