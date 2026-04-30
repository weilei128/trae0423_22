<template>
  <el-container style="height: 100%">
    <el-aside width="220px" style="background-color: #304156;">
      <div class="logo">
        <h2>建筑工地安全管理</h2>
      </div>
      <el-menu
        :default-active="$route.path"
        class="el-menu-vertical-demo"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-s-home"></i>
          <span>首页</span>
        </el-menu-item>
        <el-submenu index="personnel">
          <template slot="title">
            <i class="el-icon-s-custom"></i>
            <span>人员管理</span>
          </template>
          <el-menu-item index="/team">
            <i class="el-icon-s-flag"></i>
            <span>班组管理</span>
          </el-menu-item>
          <el-menu-item index="/worker">
            <i class="el-icon-user"></i>
            <span>工人管理</span>
          </el-menu-item>
        </el-submenu>
        <el-submenu index="inspection">
          <template slot="title">
            <i class="el-icon-s-claim"></i>
            <span>巡检任务</span>
          </template>
          <el-menu-item index="/inspection-point">
            <i class="el-icon-location"></i>
            <span>巡检点配置</span>
          </el-menu-item>
          <el-menu-item index="/check-item">
            <i class="el-icon-s-check"></i>
            <span>检查项管理</span>
          </el-menu-item>
          <el-menu-item index="/inspection-task">
            <i class="el-icon-s-claim"></i>
            <span>巡检任务</span>
          </el-menu-item>
        </el-submenu>
        <el-submenu index="hazard">
          <template slot="title">
            <i class="el-icon-warning"></i>
            <span>隐患管理</span>
          </template>
          <el-menu-item index="/hazard">
            <i class="el-icon-warning"></i>
            <span>隐患上报</span>
          </el-menu-item>
          <el-menu-item index="/rectification">
            <i class="el-icon-edit"></i>
            <span>整改跟踪</span>
          </el-menu-item>
        </el-submenu>
        <el-menu-item index="/special-equipment">
          <i class="el-icon-truck"></i>
          <span>特种设备</span>
        </el-menu-item>
        <el-submenu index="training">
          <template slot="title">
            <i class="el-icon-collection"></i>
            <span>教育培训</span>
          </template>
          <el-menu-item index="/training">
            <i class="el-icon-collection"></i>
            <span>培训管理</span>
          </el-menu-item>
          <el-menu-item index="/training-worker">
            <i class="el-icon-s-custom"></i>
            <span>培训人员</span>
          </el-menu-item>
        </el-submenu>
        <el-menu-item index="/report">
          <i class="el-icon-s-data"></i>
          <span>安全报表</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="text-align: right; font-size: 12px; border-bottom: 1px solid #eee; line-height: 60px;">
        <span style="margin-right: 20px;">欢迎您：{{ userInfo.realName || userInfo.username }}</span>
        <el-dropdown>
          <i class="el-icon-setting" style="margin-right: 15px"></i>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="handleLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Layout',
  computed: {
    ...mapGetters(['userInfo'])
  },
  methods: {
    handleLogout() {
      this.$confirm('确认退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$store.dispatch('logout')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  background-color: #263445;
}
.logo h2 {
  color: #fff;
  font-size: 18px;
  margin: 0;
}
.el-menu-vertical-demo {
  border-right: none;
}
</style>
