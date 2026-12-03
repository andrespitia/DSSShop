package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ProductRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

/** Endpoints de productos. Es una INTERFAZ: Retrofit genera la implementación. */
public interface ApiProduct {

    /** Catálogo (público). */
    @GET("api/products")
    Call<List<Product>> getProducts();

    /** Alta de producto (solo ADMIN): 201, 400, 401, 403. */
    @POST("api/products")
    Call<Product> createProduct(@Header("Authorization") String auth,
                                @Body ProductRequest product);

    /** Borrado de producto (solo ADMIN): 204, 401, 403, 404. */
    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Header("Authorization") String auth,
                             @Path("id") long id);
}