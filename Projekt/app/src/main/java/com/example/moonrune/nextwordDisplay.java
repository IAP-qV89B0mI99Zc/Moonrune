package com.example.moonrune;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class nextwordDisplay extends Fragment {



    public nextwordDisplay() {}


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }


    //Early declarations
    String accessToken;
    TextView wordNameTxt;
    TextView wordDescTxt;
    TextView wordProTxt;
    String username;
    TextView likeNum;
    RecyclerView comments;

    Button liker;
    Button reporter;
    Button poster;
    Button share;

    TextView commentTextField;
    DataCommentAdapter adapter;

    NavController navController;
    RequestQueue queue;
    String url;
    int wordLikes;
    boolean flipFlopper;
    int wordID;
    String wordName;
    String wordDesc;

    WordComment[] lister;


    JSONObject jsonObject;


    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_nextword_display, container, false);

        //Create nav
        navController = Navigation.findNavController(requireActivity(), R.id.fragmentContainerView);
        queue = Volley.newRequestQueue(requireContext());
        url = "http://10.0.2.2:5000"; //Don't ask why only this url works, it just does.
        flipFlopper = false;

        //Get bundles items
        Bundle bundle = getArguments();
        username = bundle.getString("username");
        wordName = bundle.getString("wordname");
        wordDesc = bundle.getString("worddesc");
        String wordPro = bundle.getString("wordpro");
        accessToken = bundle.getString("aToken");
        wordLikes = bundle.getInt("Likes");
        wordID = bundle.getInt("id");



        //Set items from fragements to variables
        wordNameTxt = view.findViewById(R.id.text_name);
        wordDescTxt = view.findViewById(R.id.text_description);
        wordProTxt = view.findViewById(R.id.text_pronunciation);
        likeNum = view.findViewById(R.id.like_Amount);
        liker = view.findViewById(R.id.button_like);
        reporter = view.findViewById(R.id.button_report);
        commentTextField = view.findViewById(R.id.edit_comment);
        poster = view.findViewById(R.id.button_post);
        comments = view.findViewById(R.id.recycler_comments);
        share = view.findViewById(R.id.button_share);

        wordNameTxt.setText(wordName);
        wordProTxt.setText(wordPro);
        wordDescTxt.setText(wordDesc);
        getLikes();


        //Get all comments
        getComments();

        //OnsetClick for creating a word
        liker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createWord();
                getLikes();
            }
        });

        //Reporting
        reporter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reportWord();
            }
        });

        //Posting a comment
        poster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendComment();
            }
        });

        //Posting on twitter
        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Test for twitter posting
                Intent tweet = new Intent(Intent.ACTION_VIEW);
                tweet.setData(Uri.parse("http://twitter.com/?status=" + Uri.encode(wordName+"; "+ wordDesc+ "\n Check out words like these at MoonRune!")));
                startActivity(tweet);
            }
        });
        return view;
    }

    //Create url, send post to like, again to unlike, wacky addition to like counter.
    public void createWord(){
        String likestring = url+"/"+"user"+"/"+username+"/"+"word"+"/"+wordID+"/"+"like";

        // Create a new StringRequest object with the POST method
        StringRequest stringRequest = new StringRequest(Request.Method.POST, likestring,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response != null && response.length() > 0) {
                            if(!flipFlopper){
                                wordLikes += 1;
                                flipFlopper = true;
                            }
                            else{
                                wordLikes -= 1;
                                flipFlopper = false;
                            }
                            getLikes();

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // If there is an error, display a toast message
                        Toast.makeText(getActivity(), "Error with liking", Toast.LENGTH_SHORT).show();
                    }
                }) {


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

    //Send report request to report method with token and etc, check if valid.
    public void reportWord(){
        String likestring = url+"/"+"user"+"/"+username+"/"+"word"+"/"+wordID+"/"+"report";

        // Create a new StringRequest object with the POST method
        StringRequest stringRequest = new StringRequest(Request.Method.POST, likestring,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response != null && response.length() > 0) {
                            Toast.makeText(getActivity(), "Report Successful", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // If there is an error, display a toast message
                        Toast.makeText(getActivity(), "Error with reporting, report this problem", Toast.LENGTH_SHORT).show();
                    }
                }) {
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

    //Post comment func, calling the comment creation method with user token and etc, reloads comment field if succesfull
    public void sendComment(){
        //Remove last slash after isax patcghb
        String creationString = url+"/"+"user"+"/"+"post"+"/"+"comment"+"/"+wordID;

        // Create a new StringRequest object with the POST method
        StringRequest stringRequest = new StringRequest(Request.Method.POST, creationString,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // If the response code is 200
                        if (response != null && response.length() > 0) {
                            commentTextField.setText("");
                            getComments();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // If there is an error, display a toast message
                        Toast.makeText(getActivity(), "Error creating user", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            public byte[] getBody() throws AuthFailureError {
                jsonObject = new JSONObject();
                try {
                    jsonObject.put("message", commentTextField.getText().toString());
                    jsonObject.put("user", username);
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


    //Uses comments from Word object and translates them into WordComment.Class and places them into adapter. Used to update adapter
    public void getComments(){
        String commentUrl = url+"/"+"user"+"/"+"word"+"/"+wordID+"/"+"comments";
        Response.Listener<String> responseListenerCell = response -> {
            try {
                Gson gson = new Gson();
                WordComment[] wordComments = gson.fromJson(response, WordComment[].class);

                lister = wordComments;

                // Updaterar adaptern
                adapter = new DataCommentAdapter(requireContext(), wordComments);


                comments.setHasFixedSize(true);
                comments.setLayoutManager(new LinearLayoutManager(requireContext()));
                comments.setAdapter(adapter);



            } catch (JsonSyntaxException e) {
                e.printStackTrace();
                System.out.println("Error parsing JSON response");
            }
        };
        //Lyssnar efter errors med anslutning
        Response.ErrorListener errorListener = error -> System.out.println("Error with Connection");

        //Skickar request av get, med länken url
        StringRequest stringRequestCell = new StringRequest(Request.Method.GET, commentUrl, responseListenerCell, errorListener);
        queue.add(stringRequestCell);

    };

    public void getLikes(){
        String getLikeUrl = url + "/" + "user" + "/" + "word" + "/" + "get" + "/" + wordID + "/" + "likes";
        Response.Listener<String> responseListenerCell = response -> {
            try {

                // The response is a plain string, so we can directly use it
                String likesNew = response;
                // Assuming likeNum is a TextView
                likeNum.setText(likesNew);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error processing response");
                Log.e("Test", "Error processing response: ", e);
            }
        };

        // Listener for errors with the connection
        Response.ErrorListener errorListener = error -> {
            System.out.println("Error with Connection");
        };

        // Send a GET request with the URL
        StringRequest stringRequestCell = new StringRequest(Request.Method.GET, getLikeUrl, responseListenerCell, errorListener);
        queue.add(stringRequestCell);
    }



    }























