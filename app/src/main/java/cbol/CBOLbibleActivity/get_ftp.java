package cbol.CBOLbibleActivity;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipInputStream;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Build;

public class get_ftp extends AsyncTask<String , Integer, String>
{
	 public static boolean isDownload = false;
	 public static String path;
	 public static String dbpath;
	 public static  ProgressDialog pd_ftp;
	 private Context cnt;
	 private int stage=1;
	 get_ftp(Context context,Activity actt)
     {
         cnt=context;
     }

	protected String doInBackground(String... urls) {
		try
		{

			URL get = new URL(urls[0]);
			HttpURLConnection urlConnection = (HttpURLConnection) get.openConnection();
			InputStream is = urlConnection.getInputStream();
			//HttpClient client = new DefaultHttpClient();
         	//HttpGet get = new HttpGet(urls[0]);
         //HttpResponse response = client.execute(get);
         //HttpEntity entity = response.getEntity();
         long length = urlConnection.getContentLength();
         //InputStream is = entity.getContent();
         stage=1;
         if(is != null) {
             FileOutputStream baos = new FileOutputStream(path);
             byte[] buf = new byte[4096];

             int ch = -1;

             int count = 0;
             if(length > 0) pd_ftp.setMax((int)length);
             while((ch = is.read(buf)) != -1) {

                baos.write(buf, 0, ch);

                count += ch;

                if(length > 0) {
                		//pp=(int) ((count / (float) length) * 50);
                    publishProgress(count);
                		};
             	}            
             }
         //uncompress data
        // pd_ftp.setMessage("Uncompressing progress");
         InputStream fis = new FileInputStream(path);
		 ZipInputStream zin = new  ZipInputStream(new BufferedInputStream(fis));
		 int BUFFER = 4096;
		 int count,total=0;
		 byte[] buffer = new byte[4096];
		 OutputStream fos = new FileOutputStream(dbpath);
		 BufferedOutputStream dest = new  BufferedOutputStream(fos, BUFFER);
		 stage=2;
		 //pd_ftp.setMessage("Decompressing progress");
		 if(length > 0)  pd_ftp.setMax((int)(length*3));
			 
		 while(( zin.getNextEntry()) != null) {
			 while ((count = zin.read(buffer, 0, BUFFER)) != -1) {
				   dest.write(buffer, 0, count);
				   total=total+count;
				   if(length > 0) {
               		//pp=(int) ((total / (float) length*0.28) * 50)+50;
                   publishProgress(total);
               		};
				}
			 dest.flush();
			 dest.close();
		 }
		 zin.close();
		 (new File(path)).delete();
		}
		catch(Exception ee){}
         
         return "";
      } 


   protected void onPreExecute() {
   	  super.onPreExecute();
   	  isDownload=false;
   	pd_ftp = new ProgressDialog(cnt);
      pd_ftp.setMessage("Downloading");
      pd_ftp.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
      pd_ftp.setMax(100);
      pd_ftp.setCancelable(false);
      pd_ftp.setProgress(0);
      pd_ftp.show();
   	 }
   protected void onProgressUpdate(Integer... progress) {
	   pd_ftp.setProgress(progress[0]);
	   if (stage==2)
	       pd_ftp.setMessage("Decompressing");

   }

   protected void onPostExecute(String result) {
	   super.onPostExecute(result);
	   isDownload=true;
	   if (pd_ftp!=null&& pd_ftp.isShowing())
   	    pd_ftp.dismiss();
	   if (dbpath.indexOf("parsing.db")>=0)
	   {
		   CBOLbibleActivity.parsing_local=true;
		   CBOLbibleActivity.db_parsing=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"parsing.db", null);
	   }
	   else if (dbpath.indexOf("comment.db")>=0)
	   {
		   CBOLbibleActivity.comment_local=true;
		   CBOLbibleActivity.db_comment=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"comment.db", null);
	   }
	   else if (dbpath.indexOf("cbol")>=0)
	   {
		   CBOLbibleActivity.db = SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.BIBLE_DB_File, null);
	   }
    	  
   }
   
}
