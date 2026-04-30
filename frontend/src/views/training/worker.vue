<template>
  <div class="training-worker-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="选择培训">
            <el-select v-model="searchForm.trainingId" placeholder="请选择培训" style="width: 300px;" @change="handleTrainingChange">
              <el-option v-for="item in trainingList" :key="item.id" :label="item.trainingName" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-toolbar">
          <el-button type="primary" @click="handleAdd" :disabled="!searchForm.trainingId">
            <i class="el-icon-plus"></i> 添加人员
          </el-button>
        </div>
      </div>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="workerName" label="姓名" width="100"></el-table-column>
        <el-table-column prop="workType" label="工种" width="100"></el-table-column>
        <el-table-column prop="teamName" label="所属班组" width="120"></el-table-column>
        <el-table-column prop="attendance" label="出勤情况" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.attendance === 1 ? 'success' : 'danger'">
              {{ scope.row.attendance === 1 ? '已出勤' : '未出勤' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="考试成绩" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.score !== null">{{ scope.row.score }}分</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="passed" label="是否通过" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.passed !== null" :type="scope.row.passed === 1 ? 'success' : 'danger'">
              {{ scope.row.passed === 1 ? '通过' : '未通过' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="certificateUrl" label="证书" width="150">
          <template slot-scope="scope">
            <el-link v-if="scope.row.certificateUrl" :href="scope.row.certificateUrl" target="_blank" type="primary">查看证书</el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="选择工人" prop="workerId">
          <el-select v-model="form.workerId" placeholder="请选择工人" filterable style="width: 100%;">
            <el-option v-for="item in workerList" :key="item.id" :label="item.name + ' - ' + (item.workType || '未设置')" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="出勤情况" prop="attendance">
              <el-radio-group v-model="form.attendance">
                <el-radio :label="1">已出勤</el-radio>
                <el-radio :label="0">未出勤</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否通过" prop="passed">
              <el-radio-group v-model="form.passed">
                <el-radio :label="1">通过</el-radio>
                <el-radio :label="0">未通过</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="考试成绩" prop="score">
              <el-input-number v-model="form.score" :min="0" :max="100" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="证书URL" prop="certificateUrl">
          <el-input v-model="form.certificateUrl" placeholder="请输入证书URL"></el-input>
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
  name: 'TrainingWorker',
  data() {
    return {
      loading: false,
      searchForm: {
        trainingId: null
      },
      tableData: [],
      trainingList: [],
      workerList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '添加培训人员',
      form: {
        id: null,
        trainingId: null,
        workerId: null,
        attendance: 1,
        score: null,
        passed: null,
        certificateUrl: ''
      },
      rules: {
        workerId: [{ required: true, message: '请选择工人', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadTrainingList()
    this.loadWorkerList()
    if (this.$route.query.trainingId) {
      this.searchForm.trainingId = Number(this.$route.query.trainingId)
      this.loadData()
    }
  },
  methods: {
    loadTrainingList() {
      this.$http.get('/training/list').then(res => {
        if (res.code === 200) {
          this.trainingList = res.data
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
      if (!this.searchForm.trainingId) {
        this.tableData = []
        return
      }
      this.loading = true
      this.$http.get(`/training-worker/page/by-training/${this.searchForm.trainingId}`, {
        params: {
          current: this.pagination.current,
          size: this.pagination.size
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
    handleTrainingChange() {
      this.pagination.current = 1
      this.loadData()
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        trainingId: null
      }
      this.pagination.current = 1
      this.tableData = []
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
      this.dialogTitle = '添加培训人员'
      this.form = {
        id: null,
        trainingId: this.searchForm.trainingId,
        workerId: null,
        attendance: 1,
        score: null,
        passed: null,
        certificateUrl: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑培训人员'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该培训人员吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/training-worker/${row.id}`).then(res => {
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
            ? this.$http.put('/training-worker', this.form)
            : this.$http.post('/training-worker', this.form)
          
          request.then(res => {
            if (res.code === 200) {
              this.$message.success(this.form.id ? '编辑成功' : '添加成功')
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
.training-worker-container {
  height: 100%;
}
</style>
