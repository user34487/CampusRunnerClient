package com.example.campusrunner.data.source.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.campusrunner.data.model.entity.LoginAdminInfo

@Dao
interface LoginAdminDao {

    /**
     * 插入或更新用户
     * 如果 username 已存在，直接覆盖（REPLACE）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmin(admin: LoginAdminInfo)

    /**
     * 将所有用户的登录状态置为 false
     * 用于切换账号前清理旧状态
     */
    @Query("UPDATE table_login_admin SET isCurrentLogin = 0")
    suspend fun clearLoginStatus()

    /**
     * 获取当前登录的用户 (App 启动时调用)
     */
    @Query("SELECT * FROM table_login_admin WHERE isCurrentLogin = 1 LIMIT 1")
    suspend fun getCurrentAdmin(): LoginAdminInfo?

    /**
     * 根据用户名查找用户 (可选，后续可能会用到)
     */
    @Query("SELECT * FROM table_login_admin WHERE username = :name")
    suspend fun getAdminByName(name: String): LoginAdminInfo?

    /**
     * 保存登录用户 ---
     * 这是一个事务操作：
     * 先把所有人踢下线 (isCurrentLogin = 0)
     * 再把当前这个用户设为登录状态并插入
     */
    @Transaction
    suspend fun saveLoginAdmin(admin: LoginAdminInfo) {
        clearLoginStatus()
        // 确保状态为 true
        val activeUser = admin.copy(isCurrentLogin = true)
        insertAdmin(activeUser)
    }

    /**
     * 退出登录
     * 仅修改状态，不删除数据（保留用户信息以便下次快捷登录填充头像等）
     */
    @Query("UPDATE table_login_admin SET isCurrentLogin = 0 WHERE isCurrentLogin = 1")
    suspend fun logout()

    /**
     * 根据用户名删除用户
     * @return 返回删除的行数
     */
    @Query("DELETE FROM table_login_admin WHERE username = :name")
    suspend fun deleteUserByName(name: String): Int

    /**
     * 查找所有用户
     * 排序规则：当前登录的用户 (isCurrentLogin=1) 排在第一个
     */
    @Query("SELECT * FROM table_login_admin ORDER BY isCurrentLogin DESC")
    suspend fun getAllUsers(): List<LoginAdminInfo>
}