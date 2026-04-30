<template>
  <div class="equipment-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="设备名称">
            <el-input v-model="searchForm.equipmentName" placeholder="请输入设备名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="设备类型">
            <el-select v-model="searchForm.equipmentType" placeholder="请选择设备类型" clearable>
              <el-option label="塔式起重机" value="塔式起重机"></el-option>
              <el-option label="施工升降机" value="施工升降机"></el-option>
              <el-option label="物料提升机" value="物料提升机"></el-option>
              <el-option label="高处作业吊篮" value="高处作业吊篮"></el-option>
              <el-option label="附着式升降脚手架" value="附着式升降脚手架"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="证书状态">
            <el-select v-model="searchForm.certStatus" placeholder="请选择证书状态" clearable>
              <el-option label="正常" :value="0"></el-option>
              <el-option label="即将过期" :value="1"></el-option>
              <el-option label="已过期" :value="2"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="启用" :value="1"></el-option>
              <el-option label="禁用" :value="0"></el-option>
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
          <el-button type="success" @click="handleUpdateCertStatus">
            <i class="el-icon-refresh"></i> 更新证书状态
          </el-button>
        </div>
      </div>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="equipmentName" label="设备名称" width="150"></el-table-column>
        <el-table-column prop="equipmentType" label="设备类型" width="120"></el-table-column>
        <el-table-column prop="equipmentNo" label="设备编号" width="120"></el-table-column>
        <el-table-column prop="model" label="型号" width="100"></el-table-column>
        <el-table-column prop="manufacturer" label="生产厂家" width="150"></el-table-column>
        <el-table-column prop="inspectionCertNo" label="检验证书编号" width="150"></el-table-column>
        <el-table-column prop="inspectionValidDate" label="检验有效期" width="120"></el-table-column>
        <el-table-column prop="certStatus" label="证书状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getCertStatusType(scope.row.certStatus)">
              {{ getCertStatusText(scope.row.certStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="responsiblePerson" label="责任人" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="equipmentName">
              <el-input v-model="form.equipmentName" placeholder="请输入设备名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备类型" prop="equipmentType">
              <el-select v-model="form.equipmentType" placeholder="请选择设备类型" style="width: 100%;">
                <el-option label="塔式起重机" value="塔式起重机"></el-option>
                <el-option label="施工升降机" value="施工升降机"></el-option>
                <el-option label="物料提升机" value="物料提升机"></el-option>
                <el-option label="高处作业吊篮" value="高处作业吊篮"></el-option>
                <el-option label="附着式升降脚手架" value="附着式升降脚手架"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="设备编号" prop="equipmentNo">
              <el-input v-model="form.equipmentNo" placeholder="请输入设备编号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="form.model" placeholder="请输入型号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="生产厂家" prop="manufacturer">
              <el-input v-model="form.manufacturer" placeholder="请输入生产厂家"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产日期" prop="manufactureDate">
              <el-date-picker
                v-model="form.manufactureDate"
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
            <el-form-item label="安装日期" prop="installDate">
              <el-date-picker
                v-model="form.installDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="位置" prop="location">
              <el-input v-model="form.location" placeholder="请输入位置"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider>检验证书信息</el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="检验证书编号" prop="inspectionCertNo">
              <el-input v-model="form.inspectionCertNo" placeholder="请输入检验证书编号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="检验有效期" prop="inspectionValidDate">
              <el-date-picker
                v-model="form.inspectionValidDate"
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
            <el-form-item label="责任人" prop="responsiblePerson">
              <el-input v-model="form.responsiblePerson" placeholder="请输入责任人"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任人电话" prop="responsiblePhone">
              <el-input v-model="form.responsiblePhone" placeholder="请输入责任人电话"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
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
  name: 'SpecialEquipment',
  data() {
    return {
      loading: false,
      searchForm: {
        equipmentName: '',
        equipmentType: '',
        certStatus: null,
        status: null
      },
      tableData: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增特种设备',
      form: {
        id: null,
        equipmentName: '',
        equipmentType: '',
        equipmentNo: '',
        model: '',
        manufacturer: '',
        manufactureDate: '',
        installDate: '',
        inspectionCertNo: '',
        inspectionValidDate: '',
        certStatus: 0,
        responsiblePerson: '',
        responsiblePhone: '',
        location: '',
        status: 1,
        remark: ''
      },
      rules: {
        equipmentName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
        equipmentType: [{ required: true, message: '请选择设备类型', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$http.get('/special-equipment/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          equipmentName: this.searchForm.equipmentName,
          equipmentType: this.searchForm.equipmentType,
          certStatus: this.searchForm.certStatus,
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
    getCertStatusType(status) {
      const types = ['success', 'warning', 'danger']
      return types[status] || 'info'
    },
    getCertStatusText(status) {
      const texts = ['正常', '即将过期', '已过期']
      return texts[status] || '未知'
    },
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        equipmentName: '',
        equipmentType: '',
        certStatus: null,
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
      this.dialogTitle = '新增特种设备'
      this.form = {
        id: null,
        equipmentName: '',
        equipmentType: '',
        equipmentNo: '',
        model: '',
        manufacturer: '',
        manufactureDate: '',
        installDate: '',
        inspectionCertNo: '',
        inspectionValidDate: '',
        certStatus: 0,
        responsiblePerson: '',
        responsiblePhone: '',
        location: '',
        status: 1,
        remark: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑特种设备'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该特种设备吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/special-equipment/${row.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error(res.message)
          }
        })
      }).catch(() => {})
    },
    handleUpdateCertStatus() {
      this.$http.post('/special-equipment/update-cert-status').then(res => {
        if (res.code === 200) {
          this.$message.success('证书状态更新成功')
          this.loadData()
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const request = this.form.id 
            ? this.$http.put('/special-equipment', this.form)
            : this.$http.post('/special-equipment', this.form)
          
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
.equipment-container {
  height: 100%;
}
</style>
