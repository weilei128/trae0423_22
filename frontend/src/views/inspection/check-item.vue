<template>
  <div class="check-item-container">
    <el-card>
      <div slot="header">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="所属巡检点">
            <el-select v-model="searchForm.pointId" placeholder="请选择巡检点" clearable>
              <el-option v-for="item in pointList" :key="item.id" :label="item.pointName" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="检查项名称">
            <el-input v-model="searchForm.itemName" placeholder="请输入检查项名称" clearable></el-input>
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
        <el-table-column prop="pointName" label="所属巡检点" width="150"></el-table-column>
        <el-table-column prop="itemName" label="检查项名称" width="180"></el-table-column>
        <el-table-column prop="itemContent" label="检查内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="standard" label="检查标准" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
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
        <el-form-item label="所属巡检点" prop="pointId">
          <el-select v-model="form.pointId" placeholder="请选择巡检点" style="width: 100%;">
            <el-option v-for="item in pointList" :key="item.id" :label="item.pointName" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="检查项名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入检查项名称"></el-input>
        </el-form-item>
        <el-form-item label="检查内容" prop="itemContent">
          <el-input type="textarea" v-model="form.itemContent" placeholder="请输入检查内容" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="检查标准" prop="standard">
          <el-input v-model="form.standard" placeholder="请输入检查标准"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="1" :max="100"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
  name: 'CheckItem',
  data() {
    return {
      loading: false,
      searchForm: {
        pointId: null,
        itemName: ''
      },
      tableData: [],
      pointList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增检查项',
      form: {
        id: null,
        pointId: null,
        itemName: '',
        itemContent: '',
        standard: '',
        sortOrder: 1,
        status: 1
      },
      rules: {
        pointId: [{ required: true, message: '请选择巡检点', trigger: 'change' }],
        itemName: [{ required: true, message: '请输入检查项名称', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadPointList()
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
    loadData() {
      this.loading = true
      this.$http.get('/check-item/page', {
        params: {
          current: this.pagination.current,
          size: this.pagination.size,
          pointId: this.searchForm.pointId,
          itemName: this.searchForm.itemName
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
    handleSearch() {
      this.pagination.current = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        pointId: null,
        itemName: ''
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
      this.dialogTitle = '新增检查项'
      this.form = {
        id: null,
        pointId: null,
        itemName: '',
        itemContent: '',
        standard: '',
        sortOrder: 1,
        status: 1
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑检查项'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确认删除该检查项吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.delete(`/check-item/${row.id}`).then(res => {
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
            ? this.$http.put('/check-item', this.form)
            : this.$http.post('/check-item', this.form)
          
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
.check-item-container {
  height: 100%;
}
</style>
