<template>
  <div class="centermap">
    <div class="maptitle">
      <div class="zuo"></div>
      <span class="titletext">金针菇状态直播</span>
      <div class="you"></div>
    </div>
    <div style="height:640px;background-color:#0e2e87;">
      <dv-border-box-8>
        <div style="height:600px;width:760px;padding:10px;">
          <Player :appKey="appKey" :appSecret="appSecret" :cameraId="cameraId" />
        </div>
      </dv-border-box-8>
    </div>
  </div>
  </template>

<script>
import Player from "../components/Player.vue";

export default {
  components: { Player },
  data() {
    return {
      appKey: '85641fca6aa54bf7a201d7b17b393b20',
      appSecret: '028be1a965b2ff3d695c6282029ae2c1',
      cameraId: 'BG8921310',
    };
  },
};
</script>

<style lang="scss">
/* 清除地图LOGO */
.BMap_cpyCtrl {
    display: none !important;
}

.anchorBL {
    display: none !important;
}

.centermap {
    .maptitle {
        height: 60px;
        display: flex;
        justify-content: center;
        padding-top: 10px;
        box-sizing: border-box;

        .titletext {
            font-size: 28px;
            font-weight: 900;
            letter-spacing: 6px;
            background: linear-gradient(92deg,
                    #0072ff 0%,
                    #00eaff 48.8525390625%,
                    #01aaff 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            margin: 0 10px;
        }

        .zuo,
        .you {
            background-size: 100% 100%;
            width: 29px;
            height: 20px;
            margin-top: 8px;
        }

        .zuo {
            background: url("../../../assets/bigScreen/img/xiezuo.png") no-repeat;
        }

        .you {
            background: url("../../../assets/bigScreen/img/xieyou.png") no-repeat;
        }
    }
}
</style>



