package cbol.CBOLbibleActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

import android.os.AsyncTask;

public class get_url extends AsyncTask<String , Void, String>
{
	 public static boolean isDownload = false;
	 public static String data;
	protected String doInBackground(String... urls) {
	    URL url = null;
	    URLConnection urlConnection;
	    String content;
	    try {
	     int iUrlCount = urls.length;
	    for (int i =0 ; i < iUrlCount ; i++){
	     url  = new URL(urls[i]);   
	     urlConnection = url.openConnection();
         urlConnection.setAllowUserInteraction(false);
         BufferedReader br = new BufferedReader(
                                    new InputStreamReader(
                                    urlConnection.getInputStream(),"utf-8"));
           data="";
         while ((content=br.readLine())!= null)
        	   data=data+content+"\n";
         br.close();
	    }
	     
	     
	    } catch (Exception e) {
	    		data="Error in get_url";
	    		 isDownload=true;
	    }
	    
	         return "";
	      }

   protected void onPreExecute() {
   	  //此method是在執行doInBackground以前，才會呼叫的
   	  super.onPreExecute();
   	  isDownload=false;
   	 }
   protected void onProgressUpdate(Integer... progress) {
       // Show progress
	   super.onProgressUpdate();
   }

   protected void onPostExecute(String result) {
	   super.onPostExecute(result);
	   isDownload=true;
   	
   }
	
}