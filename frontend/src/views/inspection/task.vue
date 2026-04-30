<template>
  <div class="task-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="任务名称">
            <el-input v-model="searchForm.taskName" placeholder="请输入任务名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="巡检点">
            <el-select v-model="searchForm.pointId" placeholder="请选择巡检点" clearable>
              <el-option v-for="item in pointList" :key="item.id" :label="item.pointName" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="待执行" :value="0"></el-option>
              <el-option label="执行中" :value="1"></el-option>
              <el-option label="已完成" :value="2"></el-option>
              <el-option label="已取消" :value="3"></el-option>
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
        <el-table-column prop="taskCode" label="任务编码" width="150"></el-table-column>
        <el-table-column prop="taskName" label="任务名称" width="180"></el-table-column>
        <el-table-column prop="pointName" label="巡检点" width="120"></el-table-column>
        <el-table-column prop="inspectorName" label="巡检员" width="100"></el-table-column>
        <el-table-column prop="workerName" label="陪同人员" width="100"></el-table-column>
        <el-table-column prop="planDate" label="计划日期" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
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
            <el-form-item label="任务名称" prop="taskName">
              <el-input v-model="form.taskName" placeholder="请输入任务名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务编码" prop="taskCode">
              <el-input v-model="form.taskCode" placeholder="自动生成" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="巡检点" prop="pointId">
              <el-select v-model="form.pointId" placeholder="请选择巡检点" style="width: 100%;">
                <el-option v-for="item in pointList" :key="item.id" :label="item.pointName" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="巡检员" prop="inspectorId">
              <el-select v-model="form.inspectorId" placeholder="请选择巡检员" clearable style="width: 100%;">
                <el-option v-for="item in workerList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="陪同人员" prop="workerId">
              <el-select v-model="form.workerId" placeholder="请选择陪同人员" clearable style="width: 100%;">
                <el-option v-for="item in workerList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划日期" prop="planDate">
              <el-date-picker
                v-model="form.planDate"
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
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="0">待执行</el-radio>
                <el-radio :label="1">执行中</el-radio>
                <el-radio :label="2">已完成</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" :rows="2"></el-input>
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
  name: 'InspectionTask',
  data() {
    return {
      loading: false,
      searchForm: {
        taskName: '',
        pointId: null,
        inspectorId: null,
        status: null
      },
      tableData: [],
      pointList: [],
      workerList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增巡检任务',
      form: {
        id: null,
        taskName: '',
        taskCode: '',
        pointId: null,
        inspectorId: null,
        workerId: null,
        planDate: '',
        status: 0,
        remark: ''
      },
      rules: {
        taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
        pointId: [{ required: true, message: '请选择巡检点', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadPointList()
    this.loadWorkerList()
    this.loadData()
  },
  methods: {
    loadPointList() {
      this.$http.get('/inspection-point/list').then(res => {
        if (res.code === 200) {
          this.pointList = res.data
        }
      })
    },
    loadWorkerList() {
      this.$http.get('/worker/list').then(res => {
        if (res.code === 200) {
          this.workerList = res.data
        }
      })
    },
    loadData() {
      this.loading = true
      this.$http.get('/inspection-task/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          taskName: this.searchForm.taskName,
          pointId: this.searchForm.pointId,
          inspectorId: this.searchForm.inspectorId,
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
      const types = ['info', 'primary', 'success', 'danger']
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = ['待执行', '执行中', '已完成', '已取消']
      return texts[status] || '未知'
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        taskName: '',
        pointId: null,
        inspectorId: null,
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
      this.dialogTitle = '新增巡检任务'
      this.form = {
        id: null,
        taskName: '',
        taskCode: '',
        pointId: null,
        inspectorId: null,
        workerId: null,
        planDate: '',
        status: 0,
        remark: ''
      }
      this.$http.get('/inspection-task/code').then(res => {
        if (res.code === 200) {
          this.form.taskCode = res.data.taskCode
        }
      })
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑巡检任务'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该巡检任务吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/inspection-task/${row.id}`).then(res => {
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
            ? this.$http.put('/inspection-task', this.form)
            : this.$http.post('/inspection-task', this.form)
          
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
.task-container {
  height: 100%;
}
</style>
