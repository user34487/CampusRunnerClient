package com.example.campusrunner.data.source.remote

import com.example.campusrunner.base.BaseListResponse
import com.example.campusrunner.base.BaseResponse
import com.example.campusrunner.data.model.request.LoginRequest
import com.example.campusrunner.data.model.request.RegisterRequest
import com.example.campusrunner.data.model.response.AdminResponse
import com.example.campusrunner.data.model.response.Order
import com.example.campusrunner.data.model.response.Post
import com.example.campusrunner.data.model.response.PostComment
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    /**
     * 管理员登录
     * 无需 Token，标记 No-Auth
     */
    @Headers("No-Auth: true")
    @POST("/admin/login")
    suspend fun loginAdmin(@Body req: LoginRequest): BaseResponse<String>

    /**
     * 获取管理员信息
     */
    @GET("/admin/info")
    suspend fun getAdminInfo(): BaseResponse<AdminResponse>

    /**
     * 创建管理员账号
     */
    @POST("/admin/create")
    suspend fun createAdmin(@Body req: RegisterRequest): BaseResponse<Any?>


    /**
     * 查询订单列表
     * pageNum : 页码，默认为1
     * pageSize : 每页数量，默认为10（这里不传，直接用默认值）
     * status : 订单状态，0待审核, 1待接单, 2进行中, 3待确认, 4已完成, -1审核拒绝, -2已取消，为空查所有
     * id : 用户id, 为空查所有
     * roleType : 发布者还是接单者，"publisher"发布者，"executor"接单者，不传查所有
     */
    @GET("/admin/task/list")
    suspend fun getTaskOrder(
        @Query("pageNum") page: Int,
        @Query("status") status: Int? = null,
        @Query("userId") id: Long? = null,
        @Query("roleType") roleType: String? = null
    ): BaseResponse<BaseListResponse<Order>>

    /**
     * 审核订单
     */
    @POST("/admin/task/audit/{id}")
    suspend fun auditTask(
        @Path("id") id: Long,
        @Query("pass") pass: Boolean
    ): BaseResponse<String>

    /**
     * 强制取消订单
     */
    @POST("/admin/task/force_cancel/{id}")
    suspend fun forceCancelTask(
        @Path("id") id: Long,
    ): BaseResponse<String>

    /**
     * 通过id查订单
     */
    @GET("/task/{id}")
    suspend fun getOrderById(@Path("id") id: Long): BaseResponse<Order>


    /**
     * 查询帖子列表
     * pageNum : 页码，默认为1
     * pageSize : 每页数量，默认为10（这里不传，直接用默认值）
     * status : 帖子状态，0待审核, 1审核成功，-1审核拒绝, -2已下架，为空查所有
     * id : 用户id, 为空查所有
     */
    @GET("/admin/forum/list")
    suspend fun getPost(
        @Query("pageNum") page: Int,
        @Query("status") status: Int? = null,
        @Query("userId") id: Long? = null,
    ): BaseResponse<BaseListResponse<Post>>

    /**
     * 审核帖子
     */
    @POST("/admin/forum/audit/{id}")
    suspend fun auditPost(
        @Path("id") id: Long,
        @Query("pass") pass: Boolean
    ): BaseResponse<String>

    /**
     * 强制下架帖子
     */
    @POST("/admin/forum/force_delete/{id}")
    suspend fun forceDeletePost(
        @Path("id") id: Long,
    ): BaseResponse<String>

    /**
     * 通过id查帖子
     */
    @GET("/admin/forum/{id}")
    suspend fun getPostById(@Path("id") id: Long): BaseResponse<Post>

    /**
     * 通过id查帖子评论
     */
    @GET("/admin/forum/comment/list/{id}")
    suspend fun getPostComment(
        @Path("id") id: Long,
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<PostComment>>

    /**
     * 删除帖子评论
     */
    @DELETE("/admin/forum/comment/delete/{id}")
    suspend fun deletePostComment(
        @Path("id") id: Long,
    ): BaseResponse<String>
}