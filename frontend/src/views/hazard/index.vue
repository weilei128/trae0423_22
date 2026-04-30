<template>
  <div class="hazard-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="隐患编号">
            <el-input v-model="searchForm.hazardNo" placeholder="请输入隐患编号" clearable></el-input>
          </el-form-item>
          <el-form-item label="隐患等级">
            <el-select v-model="searchForm.hazardLevel" placeholder="请选择隐患等级" clearable>
              <el-option label="一般" :value="1"></el-option>
              <el-option label="较大" :value="2"></el-option>
              <el-option label="重大" :value="3"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="待整改" :value="0"></el-option>
              <el-option label="整改中" :value="1"></el-option>
              <el-option label="待复查" :value="2"></el-option>
              <el-option label="已整改" :value="3"></el-option>
              <el-option label="已关闭" :value="4"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-toolbar">
          <el-button type="primary" @click="handleAdd">
            <i class="el-icon-plus"></i> 新增隐患
          </el-button>
        </div>
      </div>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="hazardNo" label="隐患编号" width="140"></el-table-column>
        <el-table-column prop="hazardLevel" label="隐患等级" width="100">
          <template slot-scope="scope">
            <el-tag :type="getLevelType(scope.row.hazardLevel)">
              {{ getLevelText(scope.row.hazardLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="隐患描述" show-overflow-tooltip width="200"></el-table-column>
        <el-table-column prop="location" label="隐患位置" width="150"></el-table-column>
        <el-table-column prop="reporterName" label="上报人" width="100"></el-table-column>
        <el-table-column prop="rectifyOwnerName" label="整改责任人" width="100"></el-table-column>
        <el-table-column prop="rectifyDeadline" label="整改期限" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" size="mini" @click="handleRectification(scope.row)" v-if="scope.row.status !== 4">整改</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="隐患编号" prop="hazardNo">
              <el-input v-model="form.hazardNo" placeholder="自动生成" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="隐患等级" prop="hazardLevel">
              <el-select v-model="form.hazardLevel" placeholder="请选择隐患等级" style="width: 100%;">
                <el-option label="一般" :value="1"></el-option>
                <el-option label="较大" :value="2"></el-option>
                <el-option label="重大" :value="3"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="隐患描述" prop="description">
          <el-input type="textarea" v-model="form.description" placeholder="请输入隐患描述" :rows="3"></el-input>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="隐患位置" prop="location">
              <el-input v-model="form.location" placeholder="请输入隐患位置"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="整改期限" prop="rectifyDeadline">
              <el-date-picker
                v-model="form.rectifyDeadline"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">待整改</el-radio>
            <el-radio :label="1">整改中</el-radio>
            <el-radio :label="2">待复查</el-radio>
            <el-radio :label="3">已整改</el-radio>
            <el-radio :label="4">已关闭</el-radio>
          </el-radio-group>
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
  name: 'Hazard',
  data() {
    return {
      loading: false,
      searchForm: {
        hazardNo: '',
        hazardLevel: null,
        status: null
      },
      tableData: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增隐患',
      form: {
        id: null,
        hazardNo: '',
        hazardLevel: 1,
        description: '',
        location: '',
        rectifyDeadline: '',
        status: 0
      },
      rules: {
        hazardLevel: [{ required: true, message: '请选择隐患等级', trigger: 'change' }],
        description: [{ required: true, message: '请输入隐患描述', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$http.get('/hazard/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          hazardNo: this.searchForm.hazardNo,
          hazardLevel: this.searchForm.hazardLevel,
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
    getLevelType(level) {
      const types = ['', 'success', 'warning', 'danger']
      return types[level] || ''
    },
    getLevelText(level) {
      const texts = ['', '一般', '较大', '重大']
      return texts[level] || ''
    },
    getStatusType(status) {
      const types = ['info', 'warning', '', 'success', '']
      return types[status] || ''
    },
    getStatusText(status) {
      const texts = ['待整改', '整改中', '待复查', '已整改', '已关闭']
      return texts[status] || ''
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        hazardNo: '',
        hazardLevel: null,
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
      this.dialogTitle = '新增隐患'
      this.form = {
        id: null,
        hazardNo: '',
        hazardLevel: 1,
        description: '',
        location: '',
        rectifyDeadline: '',
        status: 0
      }
      this.$http.get('/hazard/code').then(res => {
        if (res.code === 200) {
          this.form.hazardNo = res.data.hazardNo
        }
      })
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑隐患'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleRectification(row) {
      this.$message.info('整改功能请在整改跟踪页面操作')
    },
    handleDelete(row) {
      this.$confirm('确认删除该隐患吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/hazard/${row.id}`).then(res => {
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
            ? this.$http.put('/hazard', this.form)
            : this.$http.post('/hazard', this.form)
          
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
.hazard-container {
  height: 100%;
}
</style>
