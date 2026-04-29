package com.colb.tablayout;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link KampusFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class KampusFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private WebView _webView;
    private static final int REQUEST_CALL_PERMISSION = 1;
    private static final int REQUEST_CAMERA_PERMISSION = 2;

    public KampusFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment KampusFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static KampusFragment newInstance(String param1, String param2) {
        KampusFragment fragment = new KampusFragment();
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
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_kampus, container, false);
        _webView = view.findViewById(R.id.kampusWebView);
        _webView.getSettings().setJavaScriptEnabled(true);

        _webView.addJavascriptInterface(new WebAppInterface(), "Android");
        _webView.setWebViewClient(new WebViewClient());

        _webView.loadUrl("https://stmikpontianak.cloud/011100862/angular011100862");



        return view;
    }

    public class WebAppInterface
    {
        @JavascriptInterface
        public void showToast(String message)
        {
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        }
        @JavascriptInterface
        public void showSms()
        {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_APP_MESSAGING);
            getContext().startActivity(intent);
        }
        @JavascriptInterface
        public void showNotification(String title, String message)
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                if(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED){
                    ActivityCompat.requestPermissions(requireActivity(),
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                }
            }

            NotificationChannel channel = new NotificationChannel("gurabaChannel", "guraba",
                    NotificationManager.IMPORTANCE_DEFAULT);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext())
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setChannelId(channel.getId());

            NotificationManager manager = (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);
            manager.createNotificationChannel(channel);
            manager.notify(1, builder.build());
        }

        @JavascriptInterface
        public void showWhatsApp(String phoneNumber, String message)
        {
            String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + message;

            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("com.whatsapp");
                requireActivity().startActivity(intent);
            } catch (Exception e) {
                try {
                    Intent intentBusiness = new Intent(Intent.ACTION_VIEW);
                    intentBusiness.setData(Uri.parse(url));
                    intentBusiness.setPackage("com.whatsapp.w4b");
                    requireActivity().startActivity(intentBusiness);
                } catch (Exception ex) {
                    Toast.makeText(getContext(), "WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show();
                }
            }
        }

        @JavascriptInterface
        public void showCamera() {
            if (getContext() == null) return;

            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED) {

                openCamera();

            } else {

                ActivityCompat.requestPermissions(
                        requireActivity(),
                        new String[]{android.Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION
                );
            }
        }

        @JavascriptInterface
        public void showCall()
        {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            getContext().startActivity(intent);
        }

        private void dialPhone() {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:08123456789"));
            startActivity(intent);
        }

        private void openCamera() {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivity(intent);
        }
    }
}