<template>
  <div class="rectification-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="隐患编号">
            <el-input v-model="searchForm.hazardId" placeholder="请输入隐患ID" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="待整改" :value="0"></el-option>
              <el-option label="整改中" :value="1"></el-option>
              <el-option label="待复查" :value="2"></el-option>
              <el-option label="已通过" :value="3"></el-option>
              <el-option label="已驳回" :value="4"></el-option>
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
        <el-table-column prop="hazardDescription" label="隐患描述" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="rectifierName" label="整改人" width="100"></el-table-column>
        <el-table-column prop="rectifyTime" label="整改时间" width="160"></el-table-column>
        <el-table-column prop="rectifyContent" label="整改内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewerName" label="复查人" width="100"></el-table-column>
        <el-table-column prop="reviewResult" label="复查结果" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.reviewResult !== null" :type="scope.row.reviewResult === 1 ? 'success' : 'danger'">
              {{ scope.row.reviewResult === 1 ? '通过' : '驳回' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="隐患ID" prop="hazardId">
          <el-select v-model="form.hazardId" placeholder="请选择隐患" filterable style="width: 100%;">
            <el-option v-for="item in hazardList" :key="item.id" :label="item.hazardNo + ' - ' + item.description" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="整改人" prop="rectifierId">
              <el-select v-model="form.rectifierId" placeholder="请选择整改人" clearable style="width: 100%;">
                <el-option v-for="item in workerList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="整改时间" prop="rectifyTime">
              <el-date-picker
                v-model="form.rectifyTime"
                type="datetime"
                placeholder="选择时间"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="整改内容" prop="rectifyContent">
          <el-input type="textarea" v-model="form.rectifyContent" placeholder="请输入整改内容" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="整改照片" prop="imageUrls">
          <el-input v-model="form.imageUrls" placeholder="请输入照片URL（多个用逗号分隔）"></el-input>
        </el-form-item>
        <el-divider v-if="form.id">复查信息</el-divider>
        <el-row v-if="form.id">
          <el-col :span="12">
            <el-form-item label="复查人" prop="reviewerId">
              <el-select v-model="form.reviewerId" placeholder="请选择复查人" clearable style="width: 100%;">
                <el-option v-for="item in workerList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="复查时间" prop="reviewTime">
              <el-date-picker
                v-model="form.reviewTime"
                type="datetime"
                placeholder="选择时间"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.id">
          <el-col :span="12">
            <el-form-item label="复查结果" prop="reviewResult">
              <el-radio-group v-model="form.reviewResult">
                <el-radio :label="1">通过</el-radio>
                <el-radio :label="0">驳回</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="复查备注" prop="reviewRemark" v-if="form.id">
          <el-input type="textarea" v-model="form.reviewRemark" placeholder="请输入复查备注" :rows="2"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">待整改</el-radio>
            <el-radio :label="1">整改中</el-radio>
            <el-radio :label="2">待复查</el-radio>
            <el-radio :label="3">已通过</el-radio>
            <el-radio :label="4">已驳回</el-radio>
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
  name: 'Rectification',
  data() {
    return {
      loading: false,
      searchForm: {
        hazardId: null,
        status: null
      },
      tableData: [],
      hazardList: [],
      workerList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增整改记录',
      form: {
        id: null,
        hazardId: null,
        rectifierId: null,
        rectifyTime: '',
        rectifyContent: '',
        imageUrls: '',
        reviewerId: null,
        reviewTime: '',
        reviewResult: null,
        reviewRemark: '',
        status: 0
      },
      rules: {
        hazardId: [{ required: true, message: '请选择隐患', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadHazardList()
    this.loadWorkerList()
    this.loadData()
  },
  methods: {
    loadHazardList() {
      this.$http.get('/hazard/list').then(res => {
        if (res.code === 200) {
          this.hazardList = res.data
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
      this.$http.get('/rectification/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          hazardId: this.searchForm.hazardId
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
      const types = ['info', 'primary', 'warning', 'success', 'danger']
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = ['待整改', '整改中', '待复查', '已通过', '已驳回']
      return texts[status] || '未知'
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        hazardId: null,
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
      this.dialogTitle = '新增整改记录'
      this.form = {
        id: null,
        hazardId: null,
        rectifierId: null,
        rectifyTime: '',
        rectifyContent: '',
        imageUrls: '',
        reviewerId: null,
        reviewTime: '',
        reviewResult: null,
        reviewRemark: '',
        status: 0
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑整改记录'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该整改记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/rectification/${row.id}`).then(res => {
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
            ? this.$http.put('/rectification', this.form)
            : this.$http.post('/rectification', this.form)
          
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
.rectification-container {
  height: 100%;
}
</style>
