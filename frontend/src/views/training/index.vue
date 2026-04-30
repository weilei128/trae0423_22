<template>
  <div class="training-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="培训名称">
            <el-input v-model="searchForm.trainingName" placeholder="请输入培训名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="培训类型">
            <el-select v-model="searchForm.trainingType" placeholder="请选择培训类型" clearable>
              <el-option label="入场安全教育" value="入场安全教育"></el-option>
              <el-option label="专项安全培训" value="专项安全培训"></el-option>
              <el-option label="日常安全教育" value="日常安全教育"></el-option>
              <el-option label="应急演练" value="应急演练"></el-option>
              <el-option label="法规宣贯" value="法规宣贯"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="未开始" :value="0"></el-option>
              <el-option label="进行中" :value="1"></el-option>
              <el-option label="已完成" :value="2"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-toolbar">
          <el-button type="primary" @click="handleAdd">
            <i class="el-icon-plus"></i> 新增
          </el-button>
        </div>
      </div>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="trainingName" label="培训名称" width="200"></el-table-column>
        <el-table-column prop="trainingType" label="培训类型" width="120"></el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120"></el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="120"></el-table-column>
        <el-table-column prop="location" label="培训地点" width="150"></el-table-column>
        <el-table-column prop="trainer" label="培训讲师" width="100"></el-table-column>
        <el-table-column prop="duration" label="时长(小时)" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="培训内容" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" size="mini" @click="handleManageParticipants(scope.row)">人员管理</el-button>
            <el-button type="danger" size="mini" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.current"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total">
      </el-pagination>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="培训名称" prop="trainingName">
              <el-input v-model="form.trainingName" placeholder="请输入培训名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="培训类型" prop="trainingType">
              <el-select v-model="form.trainingType" placeholder="请选择培训类型" style="width: 100%;">
                <el-option label="入场安全教育" value="入场安全教育"></el-option>
                <el-option label="专项安全培训" value="专项安全培训"></el-option>
                <el-option label="日常安全教育" value="日常安全教育"></el-option>
                <el-option label="应急演练" value="应急演练"></el-option>
                <el-option label="法规宣贯" value="法规宣贯"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="form.startDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="form.endDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="培训地点" prop="location">
              <el-input v-model="form.location" placeholder="请输入培训地点"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="培训讲师" prop="trainer">
              <el-input v-model="form.trainer" placeholder="请输入培训讲师"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="时长(小时)" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="100" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="0">未开始</el-radio>
                <el-radio :label="1">进行中</el-radio>
                <el-radio :label="2">已完成</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="培训内容" prop="content">
          <el-input type="textarea" v-model="form.content" placeholder="请输入培训内容" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'Training',
  data() {
    return {
      loading: false,
      searchForm: {
        trainingName: '',
        trainingType: '',
        status: null
      },
      tableData: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增培训',
      form: {
        id: null,
        trainingName: '',
        trainingType: '',
        startDate: '',
        endDate: '',
        location: '',
        trainer: '',
        content: '',
        duration: 0,
        status: 0
      },
      rules: {
        trainingName: [{ required: true, message: '请输入培训名称', trigger: 'blur' }],
        trainingType: [{ required: true, message: '请选择培训类型', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$http.get('/training/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          trainingName: this.searchForm.trainingName,
          trainingType: this.searchForm.trainingType,
          status: this.searchForm.status
        }
      }).then(res => {
        if (res.code === 200) {
          this.tableData = res.data.records
          this.pagination.total = res.data.total
        }
      }).finally(() => {
        this.loading = false
      })
    },
    getStatusType(status) {
      const types = ['info', 'primary', 'success']
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = ['未开始', '进行中', '已完成']
      return texts[status] || '未知'
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        trainingName: '',
        trainingType: '',
        status: null
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pagination.size = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.current = val
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增培训'
      this.form = {
        id: null,
        trainingName: '',
        trainingType: '',
        startDate: '',
        endDate: '',
        location: '',
        trainer: '',
        content: '',
        duration: 0,
        status: 0
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑培训'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleManageParticipants(row) {
      this.$router.push({ path: '/training-worker', query: { trainingId: row.id, trainingName: row.trainingName } })
    },
    handleDelete(row) {
      this.$confirm('确认删除该培训吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/training/${row.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error(res.message)
          }
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const request = this.form.id 
            ? this.$http.put('/training', this.form)
            : this.$http.post('/training', this.form)
          
          request.then(res => {
            if (res.code === 200) {
              this.$message.success(this.form.id ? '编辑成功' : '新增成功')
              this.dialogVisible = false
              this.loadData()
            } else {
              this.$message.error(res.message)
            }
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.training-container {
  height: 100%;
}
</style>
