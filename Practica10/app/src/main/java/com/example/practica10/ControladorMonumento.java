package com.example.practica10;

import static com.example.practica10.Utilidades.RESULTADO_ERROR;
import static com.example.practica10.Utilidades.RESULTADO_OK;
import static com.example.practica10.Utilidades.URLSERVIDOR;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class ControladorMonumento {

    private static final String URLOBTENERMONUMENTOS = URLSERVIDOR + "obtenerTodosMonumentos.php";
    private static final String URLOBTENERMONUMENTO = URLSERVIDOR + "obtenerMonumentoID.php";

    private final Context contexto;
    private RequestQueue colavolley;

    public ControladorMonumento(Context contexto)
    {
        this.contexto = contexto;
    }

    /**
     * Obtiene todos los monumentos del servidor
     */
    public void obtenerTodosMonumentos(VolleyCallBack callBack)
    {
        pedir(URLOBTENERMONUMENTOS, callBack);
    }

    /**
     * Obtiene un monumento del servidor según su ID
     */
    public void obtenerMonumentoID(String ID, VolleyCallBack callBack)
    {
        HashMap<String, String> parametros = new HashMap<>();
        parametros.put("ID", ID);
        pedir(Utilidades.buildURL(URLOBTENERMONUMENTO, parametros), callBack);
    }

    /**
     * Hace la petición y avisa una sola vez: con todos los monumentos o con el error
     */
    private void pedir(String url, VolleyCallBack callBack)
    {
        if (colavolley == null)
        {
            colavolley = Volley.newRequestQueue(contexto);
        }

        colavolley.add(new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>()
                {
                    @Override
                    public void onResponse(JSONArray response)
                    {
                        ArrayList<Monumento> monumentos;
                        try
                        {
                            monumentos = leerMonumentos(response);
                        }
                        catch (JSONException error)
                        {
                            Log.e("Monumentos", "Respuesta no válida de " + url, error);
                            callBack.onError(contexto, "El servidor ha enviado una respuesta que no se entiende.");
                            return;
                        }
                        catch (ServidorPHPException error)
                        {
                            callBack.onError(contexto, error.getMessage());
                            return;
                        }
                        callBack.onSuccess(contexto, monumentos);
                    }
                },
                new Response.ErrorListener()
                {
                    @Override
                    public void onErrorResponse(VolleyError error)
                    {
                        Log.e("Monumentos", "Error al pedir " + url, error);
                        callBack.onError(contexto, "No se ha podido conectar con el servidor.");
                    }
                }
        ));
    }

    /**
     * Convierte la respuesta del servidor, [{"estado": 1, "mensaje": [...]}], en monumentos
     */
    static ArrayList<Monumento> leerMonumentos(JSONArray response) throws JSONException, ServidorPHPException
    {
        JSONObject respuesta = response.getJSONObject(0);

        switch (respuesta.getInt("estado"))
        {
            case RESULTADO_OK:
                break;
            case RESULTADO_ERROR:
                throw new ServidorPHPException("Error, datos incorrectos.");
            default:
                throw new ServidorPHPException("Error obteniendo los datos del servidor.");
        }

        JSONArray datos = respuesta.getJSONArray("mensaje");
        ArrayList<Monumento> monumentos = new ArrayList<>();
        for (int i = 0; i < datos.length(); i++)
        {
            JSONObject per = datos.getJSONObject(i);
            monumentos.add(new Monumento(
                    per.getString("id"),
                    per.getString("nombre"),
                    per.getString("descripcion"),
                    per.getString("fecha"),
                    per.getString("latitud"),
                    per.getString("longitud"),
                    per.getString("ciudad"),
                    per.getString("visitable"),
                    per.getString("precio"),
                    per.getString("moneda"),
                    per.getString("video"),
                    per.getString("imagen")));
        }
        return monumentos;
    }
}
