package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.Warehouse;
import retrofit2.Call;
import retrofit2.http.GET;

public interface WarehouseApi {

    @GET("api/warehouses")
    Call<List<Warehouse>> getWarehouses();
}