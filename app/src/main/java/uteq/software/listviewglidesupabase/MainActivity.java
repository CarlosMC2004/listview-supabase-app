package uteq.software.listviewglidesupabase;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    ArrayList<String> nombres = new ArrayList<>();
    ArrayList<String> correos = new ArrayList<>();
    ArrayList<String> telefonos = new ArrayList<>();
    ArrayList<String> fotos = new ArrayList<>();

    AdaptadorDirecto adaptador;

    String URL_SUPABASE = "https://bmjgbdxjyydjokvavsqm.supabase.co/rest/v1/alumnos?select=*";
    String API_KEY = "sb_publishable_vjLuxz_SUmAcoOiHjCkomg_LwPcP5Yk";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Spinner spinnerSemestre = findViewById(R.id.spinnerSemestre);
        ArrayAdapter<CharSequence> adapterSemestre = ArrayAdapter.createFromResource(this,
                R.array.opcionesSemestre, android.R.layout.simple_spinner_item);
        adapterSemestre.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSemestre.setAdapter(adapterSemestre);
        spinnerSemestre.setSelection(5);

        Spinner spinnerMaterias = findViewById(R.id.spinnerMaterias);
        ArrayAdapter<CharSequence> adapterMaterias = ArrayAdapter.createFromResource(this,
                R.array.opcionesMaterias, android.R.layout.simple_spinner_item);
        adapterMaterias.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMaterias.setAdapter(adapterMaterias);

        ListView listViewAlumnos = findViewById(R.id.listViewAlumnos);
        adaptador = new AdaptadorDirecto();
        listViewAlumnos.setAdapter(adaptador);

        consumirDatosSupabase();
    }

    private void consumirDatosSupabase() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET,
                URL_SUPABASE,
                null,
                response -> {
                    try {
                        nombres.clear(); correos.clear(); telefonos.clear(); fotos.clear();

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject alumno = response.getJSONObject(i);

                            nombres.add(alumno.getString("nombres"));
                            correos.add(alumno.getString("correo"));
                            telefonos.add(alumno.getString("telefono"));
                            fotos.add(alumno.getString("foto"));
                        }

                        adaptador.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(MainActivity.this, "Error leyendo el JSON", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(MainActivity.this, "Error conectando a Supabase", Toast.LENGTH_SHORT).show();
                    Log.e("ERROR_SUPABASE", error.toString());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("apikey", API_KEY);
                headers.put("Authorization", "Bearer " + API_KEY);
                return headers;
            }
        };

        queue.add(peticion);
    }

    class AdaptadorDirecto extends BaseAdapter {
        @Override
        public int getCount() { return nombres.size(); }

        @Override
        public Object getItem(int i) { return null; }

        @Override
        public long getItemId(int i) { return 0; }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                view = getLayoutInflater().inflate(R.layout.item_alumno, null);
            }

            TextView txtNombre = view.findViewById(R.id.txtNombre);
            TextView txtCorreo = view.findViewById(R.id.txtCorreo);
            TextView txtTelefono = view.findViewById(R.id.txtTelefono);
            ImageView imgFoto = view.findViewById(R.id.imgAlumno);

            txtNombre.setText(nombres.get(i));
            txtCorreo.setText(correos.get(i));
            txtTelefono.setText(telefonos.get(i));

            Glide.with(MainActivity.this)
                    .load(fotos.get(i))
                    .into(imgFoto);

            return view;
        }
    }
}