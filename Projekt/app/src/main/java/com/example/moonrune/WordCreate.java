package com.example.moonrune;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;



import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link WordCreate#newInstance} factory method to
 * create an instance of this fragment.
 */
public class WordCreate extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public WordCreate() {
        // Required empty public constructor
    }


    //Early Declarations
    Button submitButton;
    TextInputEditText description;
    TextInputEditText wordText;
    TextInputEditText proText;
    NavController navController;
    String url;
    String username;
    RequestQueue queue;
    JSONObject jsonObject;
    String accessToken;

    public static WordCreate newInstance(String param1, String param2) {
        WordCreate fragment = new WordCreate();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_word_create, container, false);

        //Get bundle items
        Bundle bundle = getArguments();
        username = bundle.getString("username");
        accessToken = bundle.getString("aToken");

        //Set navController
        navController = Navigation.findNavController(requireActivity(), R.id.fragmentContainerView);

        //Declare fragment items as variables
        submitButton = view.findViewById(R.id.buttonSubmit);
        description = view.findViewById(R.id.editTextDescription);
        wordText = view.findViewById(R.id.editTextWord);
        proText = view.findViewById(R.id.editTextPronunciation);

        //Misc declarations such as link
        url = "http://10.0.2.2:5000";


        //Volley for internet requests
        queue = Volley.newRequestQueue(requireContext());

        //On click for submitting a new word
        submitButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                //Where one field isn't filled in
                if (wordText.getText().toString().isEmpty()|| description.getText().toString().isEmpty() || proText.getText().toString().isEmpty()){
                    Toast.makeText(getActivity(), "Empty Text Fields", Toast.LENGTH_SHORT).show();
                }
                else{
                    //Call create word, send via bundle and move to next fragment
                    createWord();
                    bundle.putString("username", username);
                    bundle.putString("aToken", accessToken);
                    navController.navigate(R.id.action_wordCreate_to_wordQuery, bundle);
                }
            }
        });
        return view;
    }

    public void createWord(){
        //Create the url
        String creationString = url+"/"+"user"+"/"+"post"+"/"+"word";


        //Create a new StringRequest with POST
        StringRequest stringRequest = new StringRequest(Request.Method.POST, creationString,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        //If the response code is 200 do this
                        if (response != null && response.length() > 0) {
                            Toast.makeText(getActivity(), "Word posted Successfully", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //If there is an error, display a toast message
                        Toast.makeText(getActivity(), "Error creating word", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            public byte[] getBody() throws AuthFailureError {
                jsonObject = new JSONObject();
                //Send this data with the POST
                try {
                    jsonObject.put("text", wordText.getText().toString());
                    jsonObject.put("pronunciation", proText.getText().toString());
                    jsonObject.put("meaning", description.getText().toString());
                    jsonObject.put("creator", username.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return jsonObject.toString().getBytes();
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                //Sending usertoken
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + accessToken);
                return headers;
            }



        };
        // Lägger requesten till queue
        queue.add(stringRequest);

    }
}