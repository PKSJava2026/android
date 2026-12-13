package com.beta.expedition.android.api;

import com.beta.expedition.android.model.AmendmentRequest;
import com.beta.expedition.android.model.ChangeRequestDto;
import com.beta.expedition.android.model.ContractDto;
import com.beta.expedition.android.model.ContractRequest;
import com.beta.expedition.android.model.CooperationRequestDto;
import com.beta.expedition.android.model.CreateCooperationRequest;
import com.beta.expedition.android.model.CreateForwarderRequest;
import com.beta.expedition.android.model.EmailCodeRequest;
import com.beta.expedition.android.model.LoginRequest;
import com.beta.expedition.android.model.LoginResponse;
import com.beta.expedition.android.model.NotificationDto;
import com.beta.expedition.android.model.OrderDto;
import com.beta.expedition.android.model.OrderRequest;
import com.beta.expedition.android.model.RatingDto;
import com.beta.expedition.android.model.RatingRequest;
import com.beta.expedition.android.model.RatingSummaryDto;
import com.beta.expedition.android.model.RatingsOverview;
import com.beta.expedition.android.model.RegisterRequest;
import com.beta.expedition.android.model.StatItem;
import com.beta.expedition.android.model.StatusRequest;
import com.beta.expedition.android.model.TableDto;
import com.beta.expedition.android.model.UnreadCountResponse;
import com.beta.expedition.android.model.UpdatedCountResponse;
import com.beta.expedition.android.model.UserDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ExpeditionApi {

    // Auth
    @POST("/api/auth/email-code")
    Call<Void> sendEmailCode(@Body EmailCodeRequest request);

    @POST("/api/auth/register")
    Call<UserDto> register(@Body RegisterRequest request);

    @POST("/api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // Users & Forwarders
    @GET("/api/users/me")
    Call<UserDto> me();

    @GET("/api/users")
    Call<List<UserDto>> usersByRole(@Query("role") String role);

    @GET("/api/forwarders")
    Call<List<UserDto>> getForwarders();

    @POST("/api/forwarders")
    Call<UserDto> createForwarder(@Body CreateForwarderRequest request);

    @DELETE("/api/forwarders/{id}")
    Call<Void> deleteForwarder(@Path("id") long id);

    // Orders
    @POST("/api/orders")
    Call<OrderDto> createOrder(@Body OrderRequest request);

    @GET("/api/orders/my")
    Call<List<OrderDto>> getMyOrders();

    @GET("/api/orders/{id}")
    Call<OrderDto> getOrder(@Path("id") long id);

    @PUT("/api/orders/{id}")
    Call<OrderDto> updateOrder(@Path("id") long id, @Body OrderRequest request);

    @POST("/api/orders/{id}/cancel")
    Call<Void> cancelOrder(@Path("id") long id);

    @DELETE("/api/orders/{id}")
    Call<Void> deleteOrder(@Path("id") long id);

    @GET("/api/orders")
    Call<List<OrderDto>> searchOrders(
            @Query("q") String q,
            @Query("status") String status,
            @Query("from") String from,
            @Query("to") String to,
            @Query("customerId") Long customerId,
            @Query("active") boolean active,
            @Query("sort") String sort,
            @Query("desc") boolean desc
    );

    @POST("/api/orders/{id}/status")
    Call<Void> changeOrderStatus(@Path("id") long id, @Body StatusRequest request);

    // Contracts (kind = "customer-contracts" or "carrier-contracts")
    @POST("/api/{kind}")
    Call<ContractDto> createContract(@Path("kind") String kind, @Body ContractRequest request);

    @GET("/api/{kind}")
    Call<List<ContractDto>> searchContracts(
            @Path("kind") String kind,
            @Query("status") String status,
            @Query("from") String from,
            @Query("to") String to,
            @Query("date") String date,
            @Query("orderId") Long orderId,
            @Query("sort") String sort,
            @Query("desc") boolean desc
    );

    @GET("/api/{kind}/my")
    Call<List<ContractDto>> getMyContracts(@Path("kind") String kind);

    @GET("/api/{kind}/{id}")
    Call<ContractDto> getContract(@Path("kind") String kind, @Path("id") long id);

    @POST("/api/{kind}/{id}/accept")
    Call<Void> acceptContract(@Path("kind") String kind, @Path("id") long id);

    @POST("/api/{kind}/{id}/reject")
    Call<Void> rejectContract(@Path("kind") String kind, @Path("id") long id);

    // Change Requests
    @POST("/api/{kind}/{id}/amendments")
    Call<ChangeRequestDto> proposeAmendment(
            @Path("kind") String kind,
            @Path("id") long contractId,
            @Body AmendmentRequest request
    );

    @POST("/api/{kind}/{id}/terminations")
    Call<ChangeRequestDto> proposeTermination(@Path("kind") String kind, @Path("id") long contractId);

    @GET("/api/{kind}/requests")
    Call<List<ChangeRequestDto>> getOpenChangeRequests(@Path("kind") String kind);

    @POST("/api/{kind}/requests/{id}/accept")
    Call<Void> acceptChangeRequest(@Path("kind") String kind, @Path("id") long requestId);

    @POST("/api/{kind}/requests/{id}/reject")
    Call<Void> rejectChangeRequest(@Path("kind") String kind, @Path("id") long requestId);

    @POST("/api/{kind}/requests/{id}/cancel")
    Call<Void> cancelChangeRequest(@Path("kind") String kind, @Path("id") long requestId);

    // Cooperation Requests
    @POST("/api/cooperation-requests")
    Call<CooperationRequestDto> createCooperationRequest(@Body CreateCooperationRequest request);

    @GET("/api/cooperation-requests/my")
    Call<List<CooperationRequestDto>> getMyCooperationRequests();

    @POST("/api/cooperation-requests/{id}/cancel")
    Call<Void> cancelCooperationRequest(@Path("id") long id);

    @GET("/api/cooperation-requests")
    Call<List<CooperationRequestDto>> getCooperationRequests(@Query("status") String status);

    @POST("/api/cooperation-requests/{id}/contract")
    Call<ContractDto> createContractFromCooperation(
            @Path("id") long cooperationId,
            @Body ContractRequest request
    );

    // Notifications
    @GET("/api/notifications")
    Call<List<NotificationDto>> getNotifications();

    @GET("/api/notifications/unread-count")
    Call<UnreadCountResponse> getUnreadCount();

    @POST("/api/notifications/{id}/read")
    Call<Void> markNotificationRead(@Path("id") long id);

    @POST("/api/notifications/read-all")
    Call<UpdatedCountResponse> markAllNotificationsRead();

    // Ratings
    @POST("/api/orders/{id}/ratings")
    Call<RatingDto> rateOrder(@Path("id") long orderId, @Body RatingRequest request);

    @GET("/api/orders/unrated")
    Call<List<OrderDto>> getUnratedOrders();

    @GET("/api/ratings/my")
    Call<RatingsOverview> getMyRatings();

    @GET("/api/ratings/overall")
    Call<RatingSummaryDto> getOverallRating();

    // Reports & Tables
    @GET("/api/stats")
    Call<List<StatItem>> getStats();

    @GET("/api/tables")
    Call<List<String>> getTableNames();

    @GET("/api/tables/{name}")
    Call<TableDto> getTableData(@Path("name") String name);
}
