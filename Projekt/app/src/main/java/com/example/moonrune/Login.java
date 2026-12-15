package com.example.moonrune;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public class Login extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;


    //Early declarations
    Button loginButton;
    Button signinButton;
    EditText iPassword;
    EditText iUser;
    String url;
    NavController navController;
    JSONObject jsonObject;
    String accessToken;
    RequestQueue queue;

    public Login() {
        // Required empty public constructor
    }

    public static Login newInstance(String param1, String param2) {
        Login fragment = new Login();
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

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);
        //Create navControler
        navController = Navigation.findNavController(requireActivity(), R.id.fragmentContainerView);

        //Set variables as fragment items
        loginButton = view.findViewById(R.id.bLogin);
        signinButton = view.findViewById(R.id.bSignIn);
        iUser = view.findViewById(R.id.editTextText);
        iPassword = view.findViewById(R.id.editTextTextPassword);


        //Set up url and queue for intenet

        url = "http://10.0.2.2:5000";
        String webName;
        String webPassword;
        queue = Volley.newRequestQueue(requireContext());


        //Call logout to logout upon fragment creation
        logOut();
        //When loginButton is pressed create a new url
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                //Creating a stringrequest for post with username details for login. If succesfull save the token and navigate to next fragment with bundle of username and the token
                String searchString = url+"/"+"user"+"/"+"login";
                StringRequest stringRequest = new StringRequest(Request.Method.POST, searchString, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                // Kollar för gilltig response
                                if (response != null && response.length() > 0) {
                                    JSONObject jsonResponse = null;
                                    try {
                                        jsonResponse = new JSONObject(response);
                                        accessToken = jsonResponse.getString("access_token");
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }



                                    Toast.makeText(getActivity(), "Login Successful", Toast.LENGTH_SHORT).show();

                                    Bundle bundle = new Bundle();

                                    bundle.putString("username", iUser.getText().toString());
                                    bundle.putString("aToken", accessToken);
                                    navController.navigate(R.id.action_login_to_wordQuery, bundle);
                                }
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // Kommeterad ut test för inloggning
                                //Bundle bundle = new Bundle();
                                //bundle.putString("username", iUser.getText().toString());
                                //navController.navigate(R.id.action_login_to_wordQuery, bundle);

                                Toast.makeText(getActivity(), "Login failed: bad username or password", Toast.LENGTH_SHORT).show();
                            }
                        }) {

                    //Adds the inputed strings as username and password
                    @Override
                    public byte[] getBody() throws AuthFailureError {
                        jsonObject = new JSONObject();
                        try {
                            jsonObject.put("username", iUser.getText().toString());
                            jsonObject.put("password", iPassword.getText().toString());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        return jsonObject.toString().getBytes();
                    }

                    @Override
                    public Map<String, String> getHeaders() throws AuthFailureError {
                        Map<String, String> headers = new HashMap<>();
                        headers.put("Content-Type", "application/json");
                        return headers;
                    }



                };
                // Adds the request to the queue
                queue.add(stringRequest);


            }
        });

        //For creating an account you press the signinButton
        signinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create a new StringRequest object with POST
                String searchString = url+"/"+"user";
                StringRequest stringRequest = new StringRequest(Request.Method.POST, searchString,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                //If method returns 200
                                if (response != null && response.length() > 0) {
                                    Toast.makeText(getActivity(), "User created successfully", Toast.LENGTH_SHORT).show();
                                }
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // If there is an error display a toast message
                                Log.d("Bruh", "onErrorResponse: "+ jsonObject.toString());
                                Log.d("Bruh", "onErrorResponse: "+ error.toString());
                                Toast.makeText(getActivity(), "Error creating user", Toast.LENGTH_SHORT).show();
                            }
                        }) {
                    //Data to send
                    @Override
                    public byte[] getBody() throws AuthFailureError {
                        jsonObject = new JSONObject();
                        try {
                            jsonObject.put("username", iUser.getText().toString());
                            jsonObject.put("password", iPassword.getText().toString());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        return jsonObject.toString().getBytes();
                    }

                    @Override
                    public Map<String, String> getHeaders() throws AuthFailureError {
                        Map<String, String> headers = new HashMap<>();
                        headers.put("Content-Type", "application/json");
                        return headers;
                    }



                };
                // Lägger requesten till queue
                queue.add(stringRequest);
            }
        });

        // Inflate the layout for this fragment
        return view;

    }

    //Simply calls the logout method using an Authorixation token.
    private void logOut(){
        String searchString = url+"/"+"user"+"/"+"logout";
        StringRequest stringRequest = new StringRequest(Request.Method.DELETE, searchString,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response != null && response.length() > 0) {
                            Toast.makeText(getActivity(), "Logged out", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        System.out.println("This should never appear, regardless of context");
                    }
                }) {
            @Override
            public byte[] getBody() throws AuthFailureError {
                jsonObject = new JSONObject();
                try {
                    jsonObject.put("username", iUser.getText().toString());
                    jsonObject.put("password", iPassword.getText().toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return jsonObject.toString().getBytes();
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + accessToken);
                return headers;
            }



        };
        // Lägger requesten till queue
        queue.add(stringRequest);
    }



}