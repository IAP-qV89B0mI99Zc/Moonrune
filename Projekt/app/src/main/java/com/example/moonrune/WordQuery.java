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
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class WordQuery extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";




    //Early declarations
    TextView sUser;
    Button queryButton;
    TextInputEditText searchField;
    String url;
    NavController navController;
    RequestQueue queue;
    RecyclerView recyclerView;
    Switch filterToggle;
    Button createButton;
    String accessToken;
    DataAdapterSearch adapter;
    ImageButton logout;
    Boolean rViewCreated;
    public WordQuery() {
        // Required empty public constructor
    }


    public static WordQuery newInstance(String param1, String param2) {
        WordQuery fragment = new WordQuery();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_word_query, container, false);
        //Declarations of navigator, queue for internet and fragment items
        navController = Navigation.findNavController(requireActivity(), R.id.fragmentContainerView);
        queue = Volley.newRequestQueue(requireContext());

        rViewCreated = false;

        sUser = view.findViewById(R.id.user);
        searchField = view.findViewById(R.id.searchInput);
        queryButton = view.findViewById(R.id.qButton);
        recyclerView = view.findViewById(R.id.rView);
        filterToggle = view.findViewById(R.id.switch1);
        createButton = view.findViewById(R.id.newWordButton);
        logout = view.findViewById(R.id.logoutButton);
        filterToggle.setChecked(true);


        //Get items from bundle and set username to received username
        Bundle bundle = getArguments();

        String username = bundle.getString("username");
        accessToken = bundle.getString("aToken");

        sUser.setText(username);

        //Onclick for query
        queryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                url = "http://10.0.2.2:5000/user/search/"+searchField.getText();
                querySearch();
            }
        });

        //Logout
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navController.navigate(R.id.action_wordQuery_to_login);
            }
        });


        //Go to wordCreate if create button is pressed, navigate with token and username
        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bundle.putString("username", sUser.getText().toString());
                bundle.putString("aToken", accessToken);
                navController.navigate(R.id.action_wordQuery_to_wordCreate, bundle);
            }
        });











        return view;
    }

    public void querySearch(){

        //Create a response listener
        Response.Listener<String> responseListenerCell = response -> {
            try {
                //Two new arrays for words
                ArrayList<Word> wordCollection = new ArrayList<>();
                ArrayList<Word> wordCollectionNaughty = new ArrayList<>();
                Log.d("Test",response);

                //Convert recived response to WORD class format
                Gson gson = new Gson();
                Word[] word = gson.fromJson(response, Word[].class);


                //Fill the arrays with respective item depending on naughty boolean

                for (Word ord: word){
                    if(ord.getNaughty()){
                        wordCollectionNaughty.add(ord);
                    }
                    else{
                    wordCollection.add(ord);
                }   }
                Log.d("Test", word.toString());


                // Update adapter with different arrays if filterbutton is checked/not
                if (filterToggle.isChecked()){
                    adapter = new DataAdapterSearch(requireContext(), wordCollection.toArray(new Word[0]));
                }
                else{
                    adapter = new DataAdapterSearch(requireContext(), wordCollectionNaughty.toArray(new Word[0]));
                }


                //Generate the items on the adapter with the Word array and set the recycleview to show it
                adapter.setOnItemClickListener(item -> {
                    Bundle bundle = new Bundle();
                    //Navigate on pressed Words detail fragment.
                    bundle.putString("username", sUser.getText().toString());
                    bundle.putString("wordname", item.getText());
                    bundle.putString("worddesc", item.getMeaning());
                    bundle.putString("wordpro", item.getPronunciation());
                    bundle.putString("aToken", accessToken);
                    bundle.putInt("Likes", item.getLikes());
                    bundle.putInt("id", item.getId());
                    navController.navigate(R.id.action_wordQuery_to_nextwordDisplay, bundle);
                });

                recyclerView.setHasFixedSize(true);
                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                recyclerView.setAdapter(adapter);
                rViewCreated = true;


                //Test for twitter posting
                //Intent tweet = new Intent(Intent.ACTION_VIEW);
                //tweet.setData(Uri.parse("http://twitter.com/?status=" + Uri.encode(word.toString())))
                //startActivity(tweet);




            } catch (JsonSyntaxException e) {
                e.printStackTrace();
                System.out.println("Error parsing JSON response");
            }
        };
        //Listen after errors
        Response.ErrorListener errorListener = error -> System.out.println("Error with Connection");

        //Sends the request with the given url and adds it to queue
        StringRequest stringRequestCell = new StringRequest(Request.Method.GET, url, responseListenerCell, errorListener);
        queue.add(stringRequestCell);

        };




}
