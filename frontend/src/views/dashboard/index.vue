<template>
  <div class="dashboard">
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #409EFF;">
            <i class="el-icon-s-custom"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardStats.workerCount || 0 }}</div>
            <div class="stat-label">工人总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #67C23A;">
            <i class="el-icon-s-flag"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardStats.teamCount || 0 }}</div>
            <div class="stat-label">班组数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #E6A23C;">
            <i class="el-icon-warning"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardStats.pendingHazardCount || 0 }}</div>
            <div class="stat-label">待处理隐患</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #F56C6C;">
            <i class="el-icon-warning-outline"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardStats.highLevelHazardCount || 0 }}</div>
            <div class="stat-label">重大隐患</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <div slot="header">
            <span>隐患数量趋势</span>
          </div>
          <div ref="trendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <div slot="header">
            <span>隐患等级分布</span>
          </div>
          <div ref="levelChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <div slot="header">
            <span>整改率统计</span>
          </div>
          <div ref="rateChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <div slot="header">
            <span>班组安全评分</span>
          </div>
          <div ref="scoreChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      dashboardStats: {},
      trendChart: null,
      levelChart: null,
      rateChart: null,
      scoreChart: null
    }
  },
  mounted() {
    this.loadDashboardStats()
    this.loadHazardTrend()
    this.loadHazardLevelStats()
    this.loadRectificationRate()
    this.loadTeamSafetyScore()
  },
  beforeDestroy() {
    if (this.trendChart) this.trendChart.dispose()
    if (this.levelChart) this.levelChart.dispose()
    if (this.rateChart) this.rateChart.dispose()
    if (this.scoreChart) this.scoreChart.dispose()
  },
  methods: {
    loadDashboardStats() {
      this.$http.get('/report/dashboard-stats').then(res => {
        if (res.code === 200) {
          this.dashboardStats = res.data
        }
      })
    },
    loadHazardTrend() {
      this.$http.get('/report/hazard-trend').then(res => {
        if (res.code === 200) {
          this.renderTrendChart(res.data)
        }
      })
    },
    loadHazardLevelStats() {
      this.$http.get('/report/hazard-level').then(res => {
        if (res.code === 200) {
          this.renderLevelChart(res.data)
        }
      })
    },
    loadRectificationRate() {
      this.$http.get('/report/rectification-rate').then(res => {
        if (res.code === 200) {
          this.renderRateChart(res.data)
        }
      })
    },
    loadTeamSafetyScore() {
      this.$http.get('/report/team-safety-score').then(res => {
        if (res.code === 200) {
          this.renderScoreChart(res.data)
        }
      })
    },
    renderTrendChart(data) {
      this.trendChart = echarts.init(this.$refs.trendChart)
      const option = {
        tooltip: { trigger: 'axis' },
        legend: { data: ['隐患总数', '已整改'] },
        xAxis: {
          type: 'category',
          data: data.map(item => item.month)
        },
        yAxis: { type: 'value' },
        series: [
          {
            name: '隐患总数',
            type: 'line',
            data: data.map(item => item.total),
            smooth: true
          },
          {
            name: '已整改',
            type: 'line',
            data: data.map(item => item.rectified),
            smooth: true
          }
        ]
      }
      this.trendChart.setOption(option)
    },
    renderLevelChart(data) {
      this.levelChart = echarts.init(this.$refs.levelChart)
      const option = {
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [
          {
            name: '隐患等级',
            type: 'pie',
            radius: '60%',
            data: [
              { value: data.level1, name: '一般隐患', itemStyle: { color: '#67C23A' } },
              { value: data.level2, name: '较大隐患', itemStyle: { color: '#E6A23C' } },
              { value: data.level3, name: '重大隐患', itemStyle: { color: '#F56C6C' } }
            ]
          }
        ]
      }
      this.levelChart.setOption(option)
    },
    renderRateChart(data) {
      this.rateChart = echarts.init(this.$refs.rateChart)
      const option = {
        tooltip: { trigger: 'item' },
        series: [
          {
            name: '整改率',
            type: 'pie',
            radius: ['40%', '70%'],
            data: [
              { value: data.rectified, name: '已整改', itemStyle: { color: '#67C23A' } },
              { value: data.total - data.rectified, name: '未整改', itemStyle: { color: '#F56C6C' } }
            ],
            label: {
              formatter: '{b}: {c} ({d}%)'
            }
          }
        ]
      }
      this.rateChart.setOption(option)
    },
    renderScoreChart(data) {
      this.scoreChart = echarts.init(this.$refs.scoreChart)
      const option = {
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: data.map(item => item.teamName),
          axisLabel: { rotate: 45 }
        },
        yAxis: { type: 'value', max: 100 },
        series: [
          {
            name: '安全评分',
            type: 'bar',
            data: data.map(item => item.score),
            itemStyle: {
              color: function(params) {
                if (params.value >= 90) return '#67C23A'
                if (params.value >= 80) return '#E6A23C'
                return '#F56C6C'
              }
            }
          }
        ]
      }
      this.scoreChart.setOption(option)
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}
.stat-icon i {
  font-size: 30px;
  color: #fff;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}
</style>
