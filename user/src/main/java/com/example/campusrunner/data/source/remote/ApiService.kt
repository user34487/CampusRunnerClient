package com.example.campusrunner.data.source.remote

import com.example.campusrunner.base.BaseListResponse
import com.example.campusrunner.base.BaseResponse
import com.example.campusrunner.data.model.request.LoginRequest
import com.example.campusrunner.data.model.request.PostCommentRequest
import com.example.campusrunner.data.model.request.PostOrderRequest
import com.example.campusrunner.data.model.request.PostPostRequest
import com.example.campusrunner.data.model.request.RegisterRequest
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.model.response.CommentResponse
import com.example.campusrunner.data.model.response.UserResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    /**
     * 用户注册
     * 无需 Token，标记 No-Auth
     */
    @Headers("No-Auth: true")
    @POST("/user/register")
    suspend fun registerUser(@Body req: RegisterRequest): BaseResponse<String>

    /**
     * 用户登录
     * 无需 Token，标记 No-Auth
     */
    @Headers("No-Auth: true")
    @POST("/user/login")
    suspend fun loginUser(@Body req: LoginRequest): BaseResponse<String>

    /**
     * 获取用户信息
     */
    @GET("/user/info")
    suspend fun getUserInfo(): BaseResponse<UserResponse>

    /**
     * 获取他人用户信息
     */
    @GET("/user/card/{id}")
    suspend fun getOtherUserInfo(
        @Path("id") id: Long
    ): BaseResponse<UserResponse>


    /**
     * 上传文件
     * "avatar", "task", "forum", "chat", "proof" 分别对应 “头像”，“任务订单”，“论坛发帖”，“私聊”，“完成证明”
     */
    @Multipart
    @POST("/file/upload")
    suspend fun uploadFile(
        @Part file: MultipartBody.Part,
        @Part("module") module: RequestBody
    ): BaseResponse<String>


    /**
     * 发布订单
     */
    @POST("/task/create")
    suspend fun createOrder(@Body req: PostOrderRequest): BaseResponse<String>

    /**
     * 发布者取消订单
     */
    @POST("/task/cancel/{id}")
    suspend fun cancelOrder(@Path("id") id: Long): BaseResponse<String>

    /**
     * 接单
     */
    @POST("/task/grab/{id}")
    suspend fun grabTask(@Path("id") id: Long): BaseResponse<String>

    /**
     * 接单人完成订单
     */
    @POST("/task/complete/{id}")
    suspend fun completeOrder(@Path("id") id: Long): BaseResponse<String>

    /**
     * 发布者确认订单
     */
    @POST("/task/confirm/{id}")
    suspend fun confirmTask(@Path("id") id: Long): BaseResponse<String>

    /**
     * 收藏订单
     */
    @POST("/task/collect/{id}")
    suspend fun collectOrder(@Path("id") id: Long): BaseResponse<String>

    /**
     * 取消收藏订单
     */
    @POST("/task/uncollect/{id}")
    suspend fun unCollectOrder(@Path("id") id: Long): BaseResponse<String>

    /**
     * 通过id查订单
     */
    @GET("/task/{id}")
    suspend fun getOrderById(@Path("id") id: Long): BaseResponse<OrderResponse>

    /**
     * 发布订单历史记录
     */
    @GET("/task/my/published")
    suspend fun getMyOrderList(
        @Query("pageNum") page: Int,
        @Query("status") status: Int? = null
    ): BaseResponse<BaseListResponse<OrderResponse>>

    /**
     * 接受订单历史记录
     */
    @GET("/task/my/grabbed")
    suspend fun getMyGrabbedOrderList(
        @Query("pageNum") page: Int,
        @Query("status") status: Int? = null
    ): BaseResponse<BaseListResponse<OrderResponse>>

    /**
     * 收藏订单列表
     */
    @GET("/task/my/collected")
    suspend fun getMyCollectedOrderList(
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<OrderResponse>>


    /**
     * 首页订单列表
     */
    @GET("/task/home")
    suspend fun getHome(
        @Query("pageNum") page: Int,
        @Query("keyword") key: String? = null
    ): BaseResponse<BaseListResponse<OrderResponse>>

    /**
     * 他人主页订单列表
     */
    @GET("/task/user/{id}")
    suspend fun getOtherOrder(
        @Path("id") id: Long,
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<OrderResponse>>

    /**
     * 他人主页接单列表
     */
    @GET("/task/user/grabbed/{id}")
    suspend fun getOtherGrabbedOrder(
        @Path("id") id: Long,
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<OrderResponse>>


    /**
     * 发布帖子
     */
    @POST("/forum/create")
    suspend fun createPost(@Body req: PostPostRequest): BaseResponse<String>

    /**
     * 下架自己的帖子
     */
    @DELETE("/forum/delete/{id}")
    suspend fun deleteMyPost(@Path("id") id: Long): BaseResponse<String>

    /**
     * 通过id查帖子
     */
    @GET("/forum/{id}")
    suspend fun getPostById(@Path("id") id: Long): BaseResponse<PostResponse>

    /**
     * 发布帖子历史记录
     */
    @GET("/forum/my/published")
    suspend fun getMyPostList(
        @Query("pageNum") page: Int,
        @Query("status") status: Int? = null
    ): BaseResponse<BaseListResponse<PostResponse>>

    /**
     * 广场帖子列表
     */
    @GET("/forum/square")
    suspend fun getSquare(
        @Query("pageNum") page: Int,
        @Query("keyword") key: String? = null
    ): BaseResponse<BaseListResponse<PostResponse>>

    /**
     * 他人帖子列表
     */
    @GET("/forum/user/{id}")
    suspend fun getOtherPost(
        @Path("id") id: Long,
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<PostResponse>>

    /**
     * 收藏帖子
     */
    @POST("/forum/collect/{id}")
    suspend fun collectPost(@Path("id") id: Long): BaseResponse<String>

    /**
     * 取消收藏帖子
     */
    @POST("/forum/uncollect/{id}")
    suspend fun unCollectPost(@Path("id") id: Long): BaseResponse<String>

    /**
     * 收藏帖子列表
     */
    @GET("/forum/my/collected")
    suspend fun getMyCollectedPostList(
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<PostResponse>>

    /**
     * 点赞帖子
     */
    @POST("/forum/like/{id}")
    suspend fun likePost(@Path("id") id: Long): BaseResponse<String>

    /**
     * 取消点赞帖子
     */
    @POST("/forum/unlike/{id}")
    suspend fun unlikePost(@Path("id") id: Long): BaseResponse<String>

    /**
     * 发布帖子评论
     */
    @POST("/forum/comment/create")
    suspend fun createPostComment(
        @Body req: PostCommentRequest
    ): BaseResponse<CommentResponse>

    /**
     * 删除帖子评论
     */
    @DELETE("/forum/comment/delete/{id}")
    suspend fun deletePostComment(
        @Path("id") id: Long,
    ): BaseResponse<String>

    /**
     * 通过id查帖子评论
     */
    @GET("/forum/comment/list/{id}")
    suspend fun getPostComment(
        @Path("id") id: Long,
        @Query("pageNum") page: Int,
    ): BaseResponse<BaseListResponse<CommentResponse>>


    /**
     * 标记已读
     */
    @POST("/chat/read/{id}")
    suspend fun markRead(
        @Path("id") id: Long,
    ): BaseResponse<String>

    /**
     * 获取最新已读msgId
     */
    @GET("/chat/read/last/{id}")
    suspend fun getLastReadId(
        @Path("id") id: Long,
    ): BaseResponse<Long>
}