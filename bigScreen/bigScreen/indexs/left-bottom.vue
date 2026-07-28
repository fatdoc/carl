<template>
  <div id="leftBottomChart" style="width: 100%; height: 100%" ref="leftBottom"></div>
  </template>

<script>
import * as echarts from "echarts";

export default {
  name: "LeftBottom",
  props: ["list"],
  data() {
    return {
      chartInstance: null,
    };
  },
  mounted() {
    this.chartInstance = echarts.init(this.$refs.leftBottom);
    this.renderChart();
    window.addEventListener("resize", this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    if (this.chartInstance) this.chartInstance.dispose();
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
          text: "温度时序",
          top: 10,
          left: 10,
          textStyle: { color: "#ffffff", fontSize: 16 },
        },
        tooltip: { trigger: "axis" },
        grid: { left: "5%", right: "5%", top: "20%", bottom: "10%", containLabel: true },
        legend: { bottom: "0%", textStyle: { color: "#ffffff", fontSize: 14 } },
        xAxis: { type: "category", axisLabel: { color: "#ffffff" }, splitLine: { show: false }, data: this.list.map(i => i.recordId) },
        yAxis: { type: "value", name: "温度", nameLocation: "middle", nameTextStyle: { color: "#ffffff" }, axisLabel: { color: "#ffffff" } },
        series: [
          { name: "土壤温度", data: this.list.map(i => i.soilTemperature), type: "line", smooth: true },
          { name: "空气温度", data: this.list.map(i => i.airTemperature), type: "line", smooth: true },
        ],
      };
      this.chartInstance.setOption(option);
    },
    handleResize() { this.chartInstance && this.chartInstance.resize(); },
  },
};
</script>

.log-content {
  display: flex;
  flex-wrap: wrap;
  flex: 1;
}

.log-field {
  width: 220px;
  margin-right: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-type {
  width: 120px;
  align-items: flex-end;
  text-align: right;
}

.log-value {
  width: 250px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.reacquire-container {
  text-align: center;
  padding: 50px;
}

.reacquire-btn {
  display: inline-block;
  background: linear-gradient(to right, #23cdd8, #1a8fb4);
  color: white;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
  border: none;
  font-size: 16px;
  transition: all 0.3s ease;
}

.reacquire-btn:hover {
  background: linear-gradient(to right, #1a8fb4, #23cdd8);
  box-shadow: 0 0 15px rgba(35, 205, 216, 0.5);
}

.type-1 { color: #ffdb5c; } /* 属性上报 */
.type-2 { color: #ffdb5c; } /* 功能调用 */
.type-3 { color: #fb7293; } /* 事件上报 */
.type-4 { color: #ffdb5c; } /* 设备升级 */
.type-5 { color: #9fe6b8; } /* 设备上线 */
.type-6 { color: #ff9f7f; } /* 设备离线 */

.hospital-name {
  color: #23cdd8;
  font-weight: bold;
}

.device-id {
  color: #23cdd8;
}

.timestamp {
  color: #fff;
}

.value {
  color: #fff;
}

@media (max-width: 768px) {
  .stats-container {
    flex-direction: column;
  }
  
  .stat-card {
    min-width: 100%;
    margin: 5px 0;
  }
  
  .log-field {
    width: 100%;
    margin-right: 0;
  }
  
  .log-type {
    width: 100%;
    text-align: left;
  }
}
</style>



