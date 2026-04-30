<template>
  <div class="worker-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="姓名">
            <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable></el-input>
          </el-form-item>
          <el-form-item label="所属班组">
            <el-select v-model="searchForm.teamId" placeholder="请选择班组" clearable>
              <el-option v-for="item in teamList" :key="item.id" :label="item.teamName" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="证件状态">
            <el-select v-model="searchForm.certificateStatus" placeholder="请选择证件状态" clearable>
              <el-option label="正常" :value="0"></el-option>
              <el-option label="即将过期" :value="1"></el-option>
              <el-option label="已过期" :value="2"></el-option>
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
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="120"></el-table-column>
        <el-table-column prop="teamName" label="所属班组" width="120"></el-table-column>
        <el-table-column prop="workType" label="工种" width="100"></el-table-column>
        <el-table-column prop="certificateType" label="证件类型" width="150"></el-table-column>
        <el-table-column prop="certificateNo" label="证件编号" width="150"></el-table-column>
        <el-table-column prop="certificateExpireDate" label="证件有效期" width="120"></el-table-column>
        <el-table-column prop="certificateStatus" label="证件状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.certificateStatus)">
              {{ getStatusText(scope.row.certificateStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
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
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属班组" prop="teamId">
              <el-select v-model="form.teamId" placeholder="请选择班组" style="width: 100%;">
                <el-option v-for="item in teamList" :key="item.id" :label="item.teamName" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="工种" prop="workType">
              <el-input v-model="form.workType" placeholder="请输入工种"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入场日期" prop="entryDate">
              <el-date-picker
                v-model="form.entryDate"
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
            <el-form-item label="证件类型" prop="certificateType">
              <el-input v-model="form.certificateType" placeholder="请输入证件类型"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="证件编号" prop="certificateNo">
              <el-input v-model="form.certificateNo" placeholder="请输入证件编号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="证件有效期" prop="certificateExpireDate">
              <el-date-picker
                v-model="form.certificateExpireDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">在职</el-radio>
                <el-radio :label="0">离职</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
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
  name: 'Worker',
  data() {
    return {
      loading: false,
      searchForm: {
        name: '',
        teamId: null,
        certificateStatus: null
      },
      tableData: [],
      teamList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增工人',
      form: {
        id: null,
        name: '',
        idCard: '',
        phone: '',
        teamId: null,
        workType: '',
        entryDate: '',
        certificateType: '',
        certificateNo: '',
        certificateExpireDate: '',
        certificateStatus: 0,
        status: 1
      },
      rules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadTeamList()
    this.loadData()
  },
  methods: {
    loadTeamList() {
      this.$http.get('/team/list').then(res => {
        if (res.code === 200) {
          this.teamList = res.data
        }
      })
    },
    loadData() {
      this.loading = true
      this.$http.get('/worker/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          name: this.searchForm.name,
          teamId: this.searchForm.teamId,
          certificateStatus: this.searchForm.certificateStatus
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
      const types = ['', 'warning', 'danger']
      return types[status] || ''
    },
    getStatusText(status) {
      const texts = ['正常', '即将过期', '已过期']
      return texts[status] || ''
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        name: '',
        teamId: null,
        certificateStatus: null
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
      this.dialogTitle = '新增工人'
      this.form = {
        id: null,
        name: '',
        idCard: '',
        phone: '',
        teamId: null,
        workType: '',
        entryDate: '',
        certificateType: '',
        certificateNo: '',
        certificateExpireDate: '',
        certificateStatus: 0,
        status: 1
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑工人'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该工人吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/worker/${row.id}`).then(res => {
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
            ? this.$http.put('/worker', this.form)
            : this.$http.post('/worker', this.form)
          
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
.worker-container {
  height: 100%;
}
</style>
