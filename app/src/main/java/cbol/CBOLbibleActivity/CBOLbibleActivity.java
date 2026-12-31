package cbol.CBOLbibleActivity;


import java.io.BufferedInputStream;

import android.os.Build;
import android.util.Base64;
import android.webkit.JavascriptInterface;

import android.util.DisplayMetrics;
import android.view.GestureDetector;  
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.zip.ZipInputStream;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.gesture.GestureOverlayView;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.PowerManager.WakeLock;
import android.provider.Settings;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.widget.ZoomButtonsController;
import android.text.method.ScrollingMovementMethod;
import android.text.util.Linkify;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;

/***** Write by Jer-Min Tsai *****/
public class CBOLbibleActivity extends Activity {
    /** Called when the activity is first created. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent e){
        super.dispatchTouchEvent(e);
        return gestureDetector.onTouchEvent(e);
    }
    protected void onResume()
    {
    	super.onResume();
    	wakeLock.acquire();
    	if (smode==2&&buttonbarc!=null)
    	{
    		buttonbarc.setVisibility(View.VISIBLE);
    		buttonbarc.clearFocus();
    		wv_c.requestFocus();
    	}  
    	else if (smode==1&&buttonbar!=null)
    	{ 
    		buttonbar.setVisibility(View.VISIBLE);
    	   buttonbar.clearFocus();
    	   wv.requestFocus();
    	}
    	 gestureListener = new Guest();  
       gestureDetector = new GestureDetector(gestureListener);  
    }
    protected void onPause() {
        super.onPause();
        if (wv!=null)
            wv.loadUrl("javascript:noplay()");
        if (wakeLock.isHeld())
        	wakeLock.release();
    }
    protected void onStop() {
        super.onStop();
        if (wv!=null)
            wv.loadUrl("javascript:noplay()");
        if (wakeLock.isHeld())
        	wakeLock.release();
    }
    private PowerManager powerManager;
    private WakeLock wakeLock;
    LayoutInflater inflater;
    static boolean show_flag=true;
    static int rmode;//control Layout Rotate
    static int is_memo;//control the memo long press
    static String IV=null,KEY=null;
    static byte kb[]=null,ivb[]=null;
    public void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      inflater = getLayoutInflater();
      select = inflater.inflate(R.layout.main, null);
      bible = inflater.inflate(R.layout.main_bible, null);
      comment = inflater.inflate(R.layout.comment, null);
      powerManager = (PowerManager)getSystemService(Context.POWER_SERVICE);
      wakeLock=powerManager.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, getClass()
			  .getName());
      wakeLock.acquire();
      IV = getString(R.string.IV);
      KEY = getString(R.string.KEY);
      KEY=KEY+"ds";
      try
      {
            kb=KEY.getBytes("UTF-8");
            ivb=IV.getBytes("UTF-8");
      }
      catch (Exception ee){}
		SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
   	  book_pt=Integer.parseInt(settings.getString("book_pt", "0"));
   	  chap=Integer.parseInt(settings.getString("chap", "1"));
   	  if (chap<=0) chap=1;
   	  rmode=Integer.parseInt(settings.getString("rmode", "0"));
   	  if (rmode==1)
     		setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
   	  else if (rmode==2)
   		setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
   	  else
 			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
   	  sec=Integer.parseInt(settings.getString("sec", "1"));
   	  smode=Integer.parseInt(settings.getString("smode", "0"));
   	  pmode=Integer.parseInt(settings.getString("pmode", "0"));
   	  stronged=Integer.parseInt(settings.getString("stronged", "0"));
   	  Tsize=Integer.parseInt(settings.getString("Tsize", "20"));
   	  version1=Integer.parseInt(settings.getString("version1", "0"));
   	  version2=Integer.parseInt(settings.getString("version2", "-1"));
   	  text_fcolor=(0xff<<24)|Integer.parseInt(settings.getString("text_fcolor", "ffffff"),16);
   	  text_bcolor=(0xff<<24)|Integer.parseInt(settings.getString("text_bcolor", "395974"),16);
   	  web_fcolor=Integer.parseInt(settings.getString("web_fcolor", "0"),16);
	  web_bcolor=(0xff<<24)|Integer.parseInt(settings.getString("web_bcolor", "ffffff"),16);
   	  checktime=Long.parseLong(settings.getString("checktime", "0"));
   	  lparsing_version=settings.getString("lparsing_version", "");
   	  lcomment_version=settings.getString("lcomment_version", "");
   	  parsing_version=settings.getString("parsing_version", "");
   	  comment_version=settings.getString("comment_version", "");
   	  audio_version=settings.getInt("audio_version", -1);
   	  int aa=Integer.parseInt(settings.getString("isGesture", "1"));
   	  is_memo=Integer.parseInt(settings.getString("isMemo", "1"));
   	  slideUpIn = AnimationUtils.loadAnimation(this, R.anim.slide_in);
   	  slideDownOut= AnimationUtils.loadAnimation(this, R.anim.slide_out);
   	  if (aa==0) isGesture=false;
   	  else isGesture=true;
   	  RR=(web_fcolor>>16)&0xff;
     GG=(web_fcolor>>8)&0xff;
     BB=(web_fcolor)&0xff;
     TC=0;
   	  if (pd!=null && pd.isShowing())
   		  pd.dismiss();
   	   myapp=this;
   	   //getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
   	   now_context=getApplicationContext();
   	   if (gestureListener==null)
   		   gestureListener = new Guest();  
   	   if (gestureDetector==null)
   		   gestureDetector = new GestureDetector(gestureListener);  
       set_string();
       setTitle(msg_app_name+" "+msg_version);
       bible_view_load=false;
       comment_view_load=false;
						init_db();  
	   if (smode==2 && ((!parsing_local &&pmode==0) ||(!comment_local&&pmode==1)))
	   		         smode=1;//do not use network
	   if (smode==0)
      {
            seldialog();
            setContentView(bible);
           if (!bible_view_load||wv==null)
               findViews2();
      }
      else if (smode==2)
      {
          show_flag=false;
            query_db();
              setContentView(comment);
           if (!comment_view_load||wv_c==null)
                findViews3();
         settings.edit()
        .putString("smode", ""+smode)
        .apply();
        mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec);
           mhist.setSize(50);
         sntmp=settings.getString("pmode", "0");
         if (pmode==0)
            set_pmode.setText(msg_comm);
       else
           set_pmode.setText(msg_orig);
      }
      else
      {
           setContentView(bible);
           smode=1;
              String str=settings.getString("history", "");

           if (str.length()>=0)
            {
                String []tmp=str.split(",");
                str=tmp[0];
                String ttmp[]=str.split("_");
                mhist.add(0,"1_"+ttmp[0]);
                mhist.setSize(50);
                    int ibook_pt;
                    try{
                        ibook_pt=Integer.parseInt(ttmp[0].trim());
                        }
                    catch (Exception ee)
                        {
                            ibook_pt=1;
                        }
                  if (ibook_pt==-3)
                        {
                      in_search=true;
                      if (!bible_view_load||wv==null)
                       findViews2();
                       pd = ProgressDialog.show(this, "Searching", "Searching...",true,true);
                       pupdate();
                       psec=0;sec=0;
                      // wv.loadUrl("file:///android_asset/search.html");
                       wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
                      if(ttmp.length<7)
                          wv.loadUrl("file:///android_asset/search.html");
                      else
                          wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.search(ttmp[1],Integer.parseInt(ttmp[5]),Integer.parseInt(ttmp[2]),
                              Integer.parseInt(ttmp[3]),Integer.parseInt(ttmp[4]),Integer.parseInt(ttmp[6])))+"\")");
                         settings.edit()
                            .putString("book_pt", ""+book_pt)
                            .apply();
                           settings.edit()
                                .putString("chap", ""+chap)
                                .apply();
                         bot_search.setText(msg_go_text);
                    pd.dismiss();

                        }
            }
           else
           {
                  mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
               mhist.setSize(50);
           }
           if (!bible_view_load||wv==null)
               findViews2();
      }

    }
    /*********/
    Animation slideUpIn,slideDownOut;
    static Guest gestureListener; 
    public boolean onTouchEvent(MotionEvent event) {  

        if (gestureDetector.onTouchEvent(event))  
            return true;  
        else  
            return false;
    }  
    /**************/
    long dtime=0,dctime=0; 
   class Guest implements GestureDetector.OnGestureListener {  
    	        
        private  int SWIPE_MIN_DISTANCE = 200;  
        private static final int SWIPE_THRESHOLD_VELOCITY = 70;  
        Guest()//Constructor
          {
        		DisplayMetrics dm = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(dm);
            width = dm.widthPixels;
            height = dm.heightPixels;
            int mw=0;
            if (width<height)
            	mw=width;
            else
            	mw=height;
            SWIPE_MIN_DISTANCE=mw/2;
          }
        public boolean onDown(MotionEvent e) { 
        
        	 if (smode==1)
         	{
        		dtime=System.currentTimeMillis();
        		if (e.getRawY()>wv.getTop()+wv.getHeight()-50)
        		{
	         	dtime=System.currentTimeMillis();
	         	if (buttonbar.getVisibility()==View.GONE)
	         	   {
	         		buttonbar.startAnimation(slideUpIn);
	         		buttonbar.setVisibility(View.VISIBLE);
	         		buttonbar.clearFocus();
	         		wv.requestFocus();
			         	 new Thread()
			       	   		{
			                public void run() 
			                		{
			                	  while(true)
			                		  {
				             	   	try{
				             	   		if (System.currentTimeMillis()-dtime>5000)
				             	   			break;
				             	   		Thread.sleep(1000);
				             	   			}
				             	   			catch(Exception ee){};
			                		  }
			                	  runOnUiThread(new Runnable(){
			                          public void run()
			                          	{
			                        if (buttonbar.getVisibility()==View.VISIBLE)
		                        	        {
			                        	  CBOLbibleActivity.buttonbar.startAnimation(slideDownOut);
				                	      CBOLbibleActivity.buttonbar.clearFocus();
			             	   		   wv.requestFocus();
			             	   		   CBOLbibleActivity.buttonbar.setVisibility(View.GONE);
		                        	        }
			                          	}
			                           });
			                		}
			       	   }.start();
	         	   }
        		}//in button
        		else
        		{
        			runOnUiThread(new Runnable(){
                        public void run()
                        	{
                        	if ( buttonbar.getVisibility()==View.VISIBLE)
                        			{
                        		CBOLbibleActivity.buttonbar.startAnimation(slideDownOut);
                        		CBOLbibleActivity.buttonbar.clearFocus();
                        		wv.requestFocus();
                        		CBOLbibleActivity.buttonbar.setVisibility(View.GONE);;
                        			}
                        	}
                    });
        		}
        		if ( buttonbar.getVisibility()==View.VISIBLE)
    			{
        			new Thread()
	       	   		{
	                public void run() 
	                		{
	                	  while(true)
	                		  {
		             	   	try{
		             	   		if (System.currentTimeMillis()-dtime>5000)
		             	   			break;
		             	   		Thread.sleep(1000);
		             	   			}
		             	   			catch(Exception ee){};
	                		  }
	                	  runOnUiThread(new Runnable(){
	                          public void run()
	                          	{
	                        if (buttonbar.getVisibility()==View.VISIBLE)
                      	        	{
	                        	  CBOLbibleActivity.buttonbar.startAnimation(slideDownOut);
		                	      CBOLbibleActivity.buttonbar.clearFocus();
	             	   		   wv.requestFocus();
	             	   		   CBOLbibleActivity.buttonbar.setVisibility(View.GONE);
                      	        	}
	                          	}
	                           });
	                	      
	                		}
	       	   }.start();
    			}
        	
        		wv.requestFocus();
         	}
         else if (smode==2 )
     	   {
        	dctime=System.currentTimeMillis();
        	 if ( e.getRawY()>wv_c.getTop()+wv_c.getHeight()-50)
        	 {
		        	 dctime=System.currentTimeMillis();
		        	 if (buttonbarc.getVisibility()==View.GONE)
		       	   	 {
			         	buttonbarc.setVisibility(View.VISIBLE);
			         	buttonbarc.clearFocus();
			         	wv_c.requestFocus();
			         	new Thread()
			   	   			{
				            public void run() 
				            	{
				            	while(true)
			          		        {
				         	   	try{
				         	   		if (System.currentTimeMillis()-dctime>5000)
					         	   		break;
				         	   		Thread.sleep(1000);
				         	   			}
				         	   			catch(Exception ee){};
				            		}
				            	runOnUiThread(new Runnable(){
			                          public void run()
			                          	{
			                        if (buttonbarc.getVisibility()==View.VISIBLE)
		                        	        {
			                        	  CBOLbibleActivity.buttonbarc.startAnimation(slideDownOut);
							            	  CBOLbibleActivity.buttonbarc.clearFocus();
						         	   		   wv_c.requestFocus();
						         	   		CBOLbibleActivity.buttonbarc.setVisibility(View.GONE);
		                        	        }
			                          	}
			                           });
				            	
				            	}
			   	   	}.start();
		       	   	 }
        	 }
        	else
         		{
         			runOnUiThread(new Runnable(){
                         public void run()
                         	{
                         	if ( buttonbarc.getVisibility()==View.VISIBLE)
                         			{
                         		CBOLbibleActivity.buttonbarc.startAnimation(slideDownOut);
					            	CBOLbibleActivity.buttonbarc.clearFocus();
				         	   	wv_c.requestFocus();
				         	   	CBOLbibleActivity.buttonbarc.setVisibility(View.GONE);
                         			}
                         	}
                     });
         		}
        	 if (buttonbarc.getVisibility()==View.VISIBLE)
     			{
        		 new Thread()
	   	   			{
		            public void run() 
		            	{
		            	while(true)
	          		        {
		         	   	try{
		         	   		if (System.currentTimeMillis()-dctime>5000)
			         	   		break;
		         	   		Thread.sleep(1000);
		         	   			}
		         	   			catch(Exception ee){};
		            		}
		            	  runOnUiThread(new Runnable(){
	                          public void run()
	                          	{
	                        if (buttonbarc.getVisibility()==View.VISIBLE)
                      	        	{
	                        	CBOLbibleActivity.buttonbarc.startAnimation(slideDownOut);
					            	CBOLbibleActivity.buttonbarc.clearFocus();
				         	      wv_c.requestFocus();
				         	   	CBOLbibleActivity.buttonbarc.setVisibility(View.GONE);
                      	        	}
	                          	}
	                           });
		            	}
	   	   	}.start();
     			}
        	 wv_c.requestFocus();
     	}
            return false;  
        }  
       
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) 
        {  
        	   
         if (!isGesture)
        		return false;
         if ( Math.abs(velocityX) > SWIPE_THRESHOLD_VELOCITY||Math.abs(velocityY) > SWIPE_THRESHOLD_VELOCITY) 
            {
        	   if( e2.getX() - e1.getX() > SWIPE_MIN_DISTANCE)
                {  
        		   if	((e2.getY() - e1.getY()) < e2.getX() - e1.getX()) //Y less than X
           		    {  
           			if (smode==1)
           			    {
           			  if(chap_prev!=null) 
           				chap_prev.performClick();
           			   }
           			else if (smode==2)
           			  {
           				if(sec_prev!=null) 
           					sec_prev.performClick();
           			 }
           			return true;
           		  }
            	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            	if (smode==2)
            		{
            		smode=1;
	            	setContentView(bible);
	            	   if (bible_view_load==false||wv==null)
	            		   findViews2();
	            	   
            		}
            	else if (smode==1)
            		{
            		smode=2;
            		setContentView(comment);
               	   if (comment_view_load==false||wv_c==null)
               		   	findViews3();

               	 
            		}
            	settings.edit()
					.putString("smode", ""+smode)
					.apply();
            } 
        	else if ( e1.getX() - e2.getX() > SWIPE_MIN_DISTANCE) 
            { 
        		if	((e2.getY() - e1.getY()) < e1.getX() - e2.getX()) //Y less than X
       		    {  
       			if (smode==1)
       			    {
       			  if(chap_next!=null) 
       				chap_next.performClick();
       			   }
       			else if (smode==2)
       			  {
       				if(sec_next!=null) 
       					sec_next.performClick();
       			 }
       			return true;
       		  }
            	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            	if (smode==2)
            		{
            		smode=1;
	            	setContentView(bible);
	            	   if (bible_view_load==false||wv==null)
	            		   findViews2();
	            	if (!in_search)
	            	    {
	            	   query_db();
	          		  in_search=false;
	          		  bot_search.setText(msg_go_search);
	            	    }
	            	   
            		}
            	else if (smode==1)
            		{
            		smode=2;
            		setContentView(comment);
               	   if (comment_view_load==false||wv_c==null)
               		   	findViews3();
               	 
            		}
            	settings.edit()
					.putString("smode", ""+smode)
					.apply();
              
            }  
          }
            return true;  
        }  
      
        public void onLongPress(MotionEvent e) {  
        		if (is_memo!=1) return;
        	    memo = inflater.inflate(R.layout.memo, null, false);
        	    @SuppressWarnings("unused")
				pmemo mm=new pmemo(CBOLbibleActivity.this,memo);

        }  
      
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX,  
                float distanceY) {   
            return true;  
        }  

        public void onShowPress(MotionEvent e) {  

        }  

        public boolean onSingleTapUp(MotionEvent e) {   
            return true;  
        }

		public void onGesture(GestureOverlayView overlay, MotionEvent event) {

		}

		public void onGestureCancelled(GestureOverlayView overlay,
				MotionEvent event) {	
		}

		public void onGestureEnded(GestureOverlayView overlay, MotionEvent event) {			
		}

		public void onGestureStarted(GestureOverlayView overlay,
				MotionEvent event) {	
		}  
      
    } 
  	protected static final int MENU_ABOUT = Menu.FIRST+3;
  	protected static final int MENU_Quit = Menu.FIRST+4;
  	protected static final int MENU_Setup = Menu.FIRST;
  	protected static final int MENU_View = Menu.FIRST+1;
  	protected static final int MENU_Audio = Menu.FIRST+2;
  	ToggleButton GestureButton;
  	boolean isGesture=false;
  	public boolean onCreateOptionsMenu(Menu menu) {
  	      super.onCreateOptionsMenu(menu);
  	      menu.add(0, MENU_Setup, 0, msg_content);
  	      menu.add(0, MENU_Audio, 0, msg_audiobible);
  	      menu.add(0, MENU_View, 0, msg_view);
  	      menu.add(0, MENU_ABOUT, 0, msg_about);
  	      menu.add(0, MENU_Quit, 0, msg_finish);
  	      return true;
       }
  	int RR,GG,BB,TC,CC;
  	SeekBar RC,GC,BC;
  	String av_sel[];//audio versions to select
  	int av_id[];
  	public void proc_audio()
  	{  gsetupDialog = new Dialog(CBOLbibleActivity.this);
	   gsetupDialog.setTitle(msg_audiobible); 
	   View vaudio;
	   vaudio = inflater.inflate(R.layout.audio_bible, null);
		gsetupDialog.setContentView(vaudio);
		ListView audio_list=(ListView) gsetupDialog.findViewById(R.id.audio_list);
		String bb[];
		int cnt=0;
		for (int i=0;i<av.length;i++)
		  {
		  	if (avctl[i]==0) continue ;//disable
		  	else if (avctl[i]==3 ) cnt++ ;
		  	else if (avctl[i]==1 && book_pt>=39 ) cnt++ ;//new testament;
		  	else if (avctl[i]==2 && book_pt<39 ) cnt++ ;//old testament;
		  }
		bb=new String[cnt];
		av_sel=new String[cnt];
		av_id=new int[cnt];
		cnt=0;
		for (int i=0;i<av.length;i++)
		  {
		  	if (avctl[i]==0) continue ;//disable
		  	else if (avctl[i]==3 ) 
		  	{
		  		bb[cnt]=cav[i] ;
		  		av_sel[cnt]=av[i];
		  		av_id[cnt++]=i;
		  	}
		  	else if (avctl[i]==1 && book_pt>=39 )//new testament;
		  	{
		  		bb[cnt]=cav[i] ;
		  		av_sel[cnt]=av[i];
		  		av_id[cnt++]=i;
		  	}
		  	else if (avctl[i]==2 && book_pt<39 ) //old testament;
		  	{
		  		bb[cnt]=cav[i] ;
		  		av_sel[cnt]=av[i];
		  		av_id[cnt++]=i;
		  	}
		  }
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,bb);
		audio_list.setAdapter(adapter);
		audio_list.setOnItemClickListener(new OnItemClickListener()
		{
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,long arg3) 
			{
				 gsetupDialog.dismiss();
				 if (smode==2)
				  {
					   setContentView(bible);
		      	   if (bible_view_load==false||wv==null)
		      		   findViews2(); 
		      	 smode=1;
				  }
				 SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
				settings.edit().putInt("audio_version",av_id[arg2] ).apply();
				wv.loadUrl("javascript:dplay("+av_id[arg2]+")");
			}
		}
		);
		gsetupDialog.show();
  	}
    class set_av implements OnItemClickListener
    {

		public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {
			// TODO Auto-generated method stub
			
		}
    	
    }
  	public boolean onOptionsItemSelected(MenuItem item)
  	{
  	     super.onOptionsItemSelected(item);
  	      if (rmode==0) //no Layout control 
  	      {
		   	  switch(getResources().getConfiguration().orientation) {
		   	  	case Configuration.ORIENTATION_LANDSCAPE:
		   	  		setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
		   	  		break;
		   	  	case Configuration.ORIENTATION_PORTRAIT:
		   	  		setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
		   	  		break;
		   	  	default:
		   	  		setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); 
		   	  }
  	      }
	   	LayoutInflater inflater = getLayoutInflater();
  	     switch(item.getItemId()){
  	          case MENU_ABOUT:
  	        	  AlertDialog aboutDialog = gaboutDialog(msg_about_us,"");
  	        	  aboutDialog.show();
  	              break;
  	        case MENU_Audio:
  	        	proc_audio();
	        	
                break;
  	        case MENU_View:
  	        	  gsetupDialog = new Dialog(CBOLbibleActivity.this);
              gsetupDialog.setTitle(msg_view+msg_setup);
              View vsetup;
              vsetup = inflater.inflate(R.layout.vsetup, null);
              gsetupDialog.setContentView(vsetup);

              if (rmode==0)
            	  ((CompoundButton)(gsetupDialog.findViewById(R.id.Auto))).setChecked(true);
              else if (rmode==1)
            	  ((CompoundButton)(gsetupDialog.findViewById(R.id.Port))).setChecked(true);
              else if (rmode==2)
            	  ((CompoundButton)(gsetupDialog.findViewById(R.id.Land))).setChecked(true);

              stop_setup=(Button) gsetupDialog.findViewById(R.id.stop_setup);
              stop_setup.setOnClickListener(new Button.OnClickListener() {
				   public void onClick(View v) {
					   gsetupDialog.dismiss();
				       if (rmode==2)
			   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				       else if (rmode==1)
			   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
				       else
			   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
					   if (smode==1)
			       	   query_db();
				   }
				  });
              Button bot_reset=(Button) gsetupDialog.findViewById(R.id.bot_reset);
              bot_reset.setOnClickListener(new Button.OnClickListener() {
				   public void onClick(View v) {
					     text_fcolor=0xffffff;
				   	  text_bcolor=0x395974;
				   	  web_fcolor=0;
				   	  web_bcolor=0xffffff;
				   	  Tsize=20;
				   	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
					  settings.edit()
					  .putString("web_bcolor", ""+String.format("%06x",web_bcolor))
					  .apply();
					  settings.edit()
					  .putString("web_fcolor", ""+String.format("%06x",web_fcolor))
					  .apply();
					  settings.edit()
					  .putString("text_fcolor", ""+String.format("%06x",text_fcolor))
					  .apply();
					  settings.edit()
					  .putString("text_bcolor", ""+String.format("%06x",text_bcolor))
					  .apply();
					  settings.edit()
					  .putString("Tsize", ""+Tsize)
					  .apply();
					  if (TC==0)
					  {
						  RR=(web_fcolor>>16)&0xff;
		                GG=(web_fcolor>>8)&0xff;
		                BB=(web_fcolor)&0xff;
					  }
					  else if (TC==1)
					  {	  
		            	 RR=(web_bcolor>>16)&0xff;
		                GG=(web_bcolor>>8)&0xff;
		                BB=(web_bcolor)&0xff;
					  }
					  else if (TC==2)
					  {
		            	 RR=(text_fcolor>>16)&0xff;
		                GG=(text_fcolor>>8)&0xff;
		                BB=(text_fcolor)&0xff;
					  }
					  else if (TC==3)
					  {
		            	 RR=(text_bcolor>>16)&0xff;
		                GG=(text_bcolor>>8)&0xff;
		                BB=(text_bcolor)&0xff;
					  }
					  RC.setProgress(RR);
						GC.setProgress(GG);
						BC.setProgress(BB);
						text_size.setProgress(Tsize-5);
						((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",web_fcolor)+"\">W</font></div>","text/html","utf-8");
						((WebView) gsetupDialog.findViewById(R.id.sample_v)).setBackgroundColor(255<<24|web_bcolor);
						((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setTextColor(255<<24|text_fcolor);
						((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setBackgroundColor(255<<24|text_bcolor);
					  if (wv!=null)
					  {
							wv.setBackgroundColor(255<<24|web_bcolor);
							wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							wv.getSettings().setDefaultFontSize(Tsize);
					  }
						if (wv_c!=null)
						{
							wv_c.setBackgroundColor(255<<24|web_bcolor);
							wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							wv_c.getSettings().setDefaultFontSize(Tsize);
						}
						if (rdic!=null)
						{
							rdic.setBackgroundColor(255<<24|text_bcolor);
							rdic.setTextColor(255<<24|text_fcolor);
							rdic.setTextSize(Tsize);

						}
						if (cdic!=null)
						{
							cdic.setBackgroundColor(255<<24|text_bcolor);
							cdic.setTextColor(255<<24|text_fcolor);
							cdic.setTextSize(Tsize);
						}
					        
				   }
				  });
              /**** Text Color **/
				TC=0;
				 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",web_fcolor)+"\">W</font></div>","text/html","utf-8");
				 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).setBackgroundColor(255<<24|web_bcolor);
				 ((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setTextColor(255<<24|text_fcolor);
				 ((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setBackgroundColor(255<<24|text_bcolor);
				RC=(SeekBar)gsetupDialog.findViewById(R.id.seekBar_RC);
				GC=(SeekBar)gsetupDialog.findViewById(R.id.seekBar_GC);
			   BC=(SeekBar)gsetupDialog.findViewById(R.id.seekBar_BC);
				RC.setMax(255);
				GC.setMax(255);
				BC.setMax(255);
				RC.setProgress(RR);
				GC.setProgress(GG);
				BC.setProgress(BB);
				RC.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
					public void onStopTrackingTouch(SeekBar seekBar) {
						if (TC==0)
						{
							web_fcolor=(RR<<16)|(GG<<8)|BB;
							if (wv!=null)
								wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							if (wv_c!=null)
								wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_fcolor", ""+String.format("%06x",web_fcolor))
							  .apply();
							  
							}
						else 	if (TC==1)
						{
							if (wv!=null)
								wv.setBackgroundColor(CC);
							if (wv_c!=null)
								wv_c.setBackgroundColor(CC);
							web_bcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_bcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
					   else	if (TC==2)
						{
							if (rdic!=null)
								rdic.setTextColor(CC);
							if (cdic!=null)
								cdic.setTextColor(CC);
							text_fcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("text_fcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
						else 	if (TC==3)
							{
								if (rdic!=null)
									rdic.setBackgroundColor(CC);
								if (cdic!=null)
									cdic.setBackgroundColor(CC);
								text_bcolor=CC;
								SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
								  settings.edit()
								  .putString("text_bcolor", ""+String.format("%06x",CC&0xffffff))
								  .apply();
							}
						
					}
					public void onStartTrackingTouch(SeekBar seekBar) {							
					}
					
					public void onProgressChanged(SeekBar seekBar, int progress,
							boolean fromUser) {
							RR=progress;
							CC=(255<<24)|(RR<<16)|(GG<<8)|BB;
							if (TC==0)
							{
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==1)
							{
								   ((WebView) gsetupDialog.findViewById(R.id.sample_v)).setBackgroundColor(CC);
									 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",web_fcolor)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==2)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setTextColor(CC);
							else if (TC==3)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setBackgroundColor(CC);
						}
		   } );
				GC.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
					public void onStopTrackingTouch(SeekBar seekBar) {
						if (TC==0)
						{
							web_fcolor=(RR<<16)|(GG<<8)|BB;
							if (wv!=null)
								wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							if (wv_c!=null)
								wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							
							  
							  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_fcolor", ""+String.format("%06x",web_fcolor))
							  .apply();
							}
						else 	if (TC==1)
						{
							if (wv!=null)
								wv.setBackgroundColor(CC);
							if (wv_c!=null)
								wv_c.setBackgroundColor(CC);
							web_bcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_bcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
					   else	if (TC==2)
						{
							if (rdic!=null)
								rdic.setTextColor(CC);
							if (cdic!=null)
								cdic.setTextColor(CC);
							text_fcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("text_fcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
						else 	if (TC==3)
							{
								if (rdic!=null)
									rdic.setBackgroundColor(CC);
								if (cdic!=null)
									cdic.setBackgroundColor(CC);
								text_bcolor=CC;
								SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
								  settings.edit()
								  .putString("text_bcolor", ""+String.format("%06x",CC&0xffffff))
								  .apply();
							}
					}
					public void onStartTrackingTouch(SeekBar seekBar) {							
					}
					
					public void onProgressChanged(SeekBar seekBar, int progress,
							boolean fromUser) {
							GG=progress;
							CC=(255<<24)|(RR<<16)|(GG<<8)|BB;
							if (TC==0)
							{
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==1)
							{
								   ((WebView) gsetupDialog.findViewById(R.id.sample_v)).setBackgroundColor(CC);
									 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",web_fcolor)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==2)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setTextColor(CC);
							else if (TC==3)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setBackgroundColor(CC);
						}
		   } );
				BC.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
					public void onStopTrackingTouch(SeekBar seekBar) {
						if (TC==0)
						{
							web_fcolor=(RR<<16)|(GG<<8)|BB;
							if (wv!=null)
								wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							if (wv_c!=null)
								wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
							  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_fcolor", ""+String.format("%06x",web_fcolor))
							  .apply();
							}
						else 	if (TC==1)
						{
							if (wv!=null)
								wv.setBackgroundColor(CC);
							if (wv_c!=null)
								wv_c.setBackgroundColor(CC);
							web_bcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("web_bcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
					   else	if (TC==2)
						{
							if (rdic!=null)
								rdic.setTextColor(CC);
							if (cdic!=null)
								cdic.setTextColor(CC);
							text_fcolor=CC;
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("text_fcolor", ""+String.format("%06x",CC&0xffffff))
							  .apply();
						}
						else 	if (TC==3)
							{
								if (rdic!=null)
									rdic.setBackgroundColor(CC);
								if (cdic!=null)
									cdic.setBackgroundColor(CC);
								text_bcolor=CC;
								SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
								  settings.edit()
								  .putString("text_bcolor", ""+String.format("%06x",CC&0xffffff))
								  .apply();
							}
					}
					public void onStartTrackingTouch(SeekBar seekBar) {							
					}
					
					public void onProgressChanged(SeekBar seekBar, int progress,
							boolean fromUser) {
							BB=progress;
							CC=(255<<24)|(RR<<16)|(GG<<8)|BB;
							if (TC==0)
							{
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
								 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==1)
							{
								   ((WebView) gsetupDialog.findViewById(R.id.sample_v)).setBackgroundColor(CC);
									 ((WebView) gsetupDialog.findViewById(R.id.sample_v)).loadData("<div id=\"txt\"><font size=\"3\" color=\"#"+String.format("%06x",(RR<<16)|(GG<<8)|BB)+"\">W</font></div>","text/html","utf-8");
							}
							else if (TC==2)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setTextColor(CC);
							else if (TC==3)
								((TextView) gsetupDialog.findViewById(R.id.sample_txt)).setBackgroundColor(CC);
						}
		   } );
				RadioGroup rgc=(RadioGroup)gsetupDialog.findViewById(R.id.RG_C);
				rgc.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
				    public void onCheckedChanged(RadioGroup group, final int checkedId) {
				        switch (checkedId) {
				            case R.id.wfcolor:
				                RR=(web_fcolor>>16)&0xff;
				                GG=(web_fcolor>>8)&0xff;
				                BB=(web_fcolor)&0xff;
				                TC=0;
				                break;
				            case R.id.wbcolor:
				            	 RR=(web_bcolor>>16)&0xff;
				                GG=(web_bcolor>>8)&0xff;
				                BB=(web_bcolor)&0xff;
				                TC=1;
				                break;
				            case R.id.tfcolor:
				            	 RR=(text_fcolor>>16)&0xff;
				                GG=(text_fcolor>>8)&0xff;
				                BB=(text_fcolor)&0xff;
				                TC=2;
				                break;
				            case R.id.tbcolor:
				            	 RR=(text_bcolor>>16)&0xff;
				                GG=(text_bcolor>>8)&0xff;
				                BB=(text_bcolor)&0xff;
				                TC=3;
				                break;
				            }
				        RC.setProgress(RR);
						  GC.setProgress(GG);
						  BC.setProgress(BB);
				    }});
				/***** Layout Rotation Control ******/
				
				RadioGroup rot=(RadioGroup)gsetupDialog.findViewById(R.id.Rot);
				rot.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
				    public void onCheckedChanged(RadioGroup group, final int checkedId) {
				        switch (checkedId) {
				            case R.id.Auto:
				                rmode=0;
				                break;
				            case R.id.Port:
				                rmode=1;
				                break;
				            case R.id.Land:
				            	   rmode=2;
				                break; 
				            } 
				    	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
						  settings.edit()
						  .putString("rmode", ""+rmode)
						  .apply();
				    }});
				
				
				/****/
                 /**** Text Size ***/
              text_size=(SeekBar)gsetupDialog.findViewById(R.id.seekBar_textsize);
			    text_size.setMax(35);
			    text_size.setProgress(Tsize-5);
				((TextView)gsetupDialog.findViewById(R.id.texts)).setText(msg_text_size+":"+Tsize+"pt");
			   text_size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
						public void onStopTrackingTouch(SeekBar seekBar) {
							if (rdic!=null)
								rdic.setTextSize(Tsize);
							if (cdic!=null)
								cdic.setTextSize(Tsize);
							if (wv!=null)
								wv.getSettings().setDefaultFontSize(Tsize);
							if (wv_c!=null)
								wv_c.getSettings().setDefaultFontSize(Tsize);
							SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
							  settings.edit()
							  .putString("Tsize", ""+Tsize)
							  .apply();
						}
						public void onStartTrackingTouch(SeekBar seekBar) {							
						}
						 
						public void onProgressChanged(SeekBar seekBar, int progress,
								boolean fromUser) {
							TextView tv = (TextView)gsetupDialog.findViewById(R.id.texts);
							Tsize=progress+5;
							tv.setText(msg_text_size+":"+Tsize+"pt");
							
							}
			   } );
			  
              gsetupDialog.show();  
              if (smode==1)
                  {
				   buttonbar.requestLayout();
				   buttonbar.clearFocus();
				   wv.requestFocus();
                  }
			   else if (smode==2)
			   {
				   buttonbarc.requestLayout();
				   buttonbarc.clearFocus();
				   wv_c.requestFocus();
			   }
  	        	       break;
  	        case MENU_Setup:
  	        	    gsetupDialog = new Dialog(CBOLbibleActivity.this);
                gsetupDialog.setTitle(msg_content+msg_setup);
                View setup;
                setup = inflater.inflate(R.layout.setup, null);
                gsetupDialog.setContentView(setup);
        			 strongckbox=(CheckBox)gsetupDialog.findViewById(R.id.strongbox);
        			 stop_setup=(Button) gsetupDialog.findViewById(R.id.stop_setup);
        			 parsing_download=(Button) gsetupDialog.findViewById(R.id.parsing_download);
        			 comment_download=(Button) gsetupDialog.findViewById(R.id.comment_download);
        			 version1_download=(Button) gsetupDialog.findViewById(R.id.version1_download);
        			 version2_download=(Button) gsetupDialog.findViewById(R.id.version2_download);
        			 GestureButton=(ToggleButton) gsetupDialog.findViewById(R.id.GestureButton);
        			 GestureButton.setChecked(isGesture);  				 
        			 //long blockSize = statFs.getBlockSize();
        			 //long availableBlocks = statFs.getAvailableBlocks();
        			 //disk_size=availableBlocks * blockSize;
					 disk_size=this.getExternalFilesDir(null).getUsableSpace();
				GestureButton.setOnCheckedChangeListener(
        					 new ToggleButton.OnCheckedChangeListener() { 
        				    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        				        if (isChecked) 
        				        		isGesture=true;
        				        else
        				        	   isGesture=false;
        				        SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
        				        if (isGesture)
	          					 settings.edit()
	          			       	.putString("isGesture", "1")
	          			       	.apply();
        				        else
        				        	settings.edit()
    	          			       	.putString("isGesture", "0")
    	          			       	.apply();
        				    }
        				});
        			 if (version1>=0 && bible_data[version1].can_download )
        			 {
        				 version1_download.setEnabled(true);
	        			 if ( bible_data[version1].downloaded==0)
	        			 {
	        				 version1_download.setText(msg_download);
	        				 if (disk_size<26214400)//25M
	        				 {
	        					 version1_download.setEnabled(false);
	        				 }
	        				 version1_download.setOnClickListener(new Button.OnClickListener() {
	          				   public void onClick(View v) {
	          					   get_ftp gf=new get_ftp(v.getContext(),myapp);
	          					   if (bible_data[version1].book.equals("unv"))
	          					   		{
	          						   	get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
	          						   	get_ftp.dbpath=BIBLE_DB_File;
	          					   		}
	          					   else
	          					   		{
	          						   	get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
	          						   	get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".db";
	          					   		}
	          					   if (!web_call.chkConnectionStatus())
	       					      		{
	          						   mHandler.post(new Runnable() {    
	       			                   public void run() {    
	       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
	       			                   			}    
	          						   		}); 
	          						   return;	
	       					      		}
	          					 if (bible_data[version1].book.equals("unv"))
	          						gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
	          					if (bible_data[version1].dpath!=null)//ncv
	          						gf.execute(bible_data[version1].dpath+"bible_"+DB_PRE+"little.zip");
	          					 else
		          					 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version1].book+".zip");
	          					   pupdate();
	          					   version1_download.setText(msg_erase);
	          					   bible_data[version1].downloaded=1;
	          					  version1_download.setEnabled(false);
	          					 bible_data[version1].lversion=bible_data[version1].nversion;//save version
	          					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
	          					 settings.edit()
	          			       	.putString(bible_data[version1].book+"_ver", bible_data[version1].lversion)
	          			       	.apply();
	          				   }
	          				  });
	        			 }
	        			 else if ( !bible_data[version1].nversion.equals(bible_data[version1].lversion)&&disk_size> 8388608)//check update
	        			 {
	        				 version1_download.setText(msg_upgrade);
	        				 version1_download.setOnClickListener(new Button.OnClickListener() {
	          				   public void onClick(View v) {
	          					 if (db1==db)
					   		  			db1=null;
	          					 if (db1!=null)
	          						 db1.close();
	          					 get_ftp gf=new get_ftp(v.getContext(),myapp);
	          					if (bible_data[version1].book.equals("unv"))
      					   			{
	          							db.close();
	          							 //(new File(BIBLE_DB_File)).delete();
	          							get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
	          							get_ftp.dbpath=BIBLE_DB_File;
      					   			}
	          					else
	          						{
	          						 //(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".db")).delete();
		          					 (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".zip")).delete();
		          					get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
		          					get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".db";
	          						}
	          					if (!web_call.chkConnectionStatus())
	       					       {
	       						   	mHandler.post(new Runnable() {    
	       			                   public void run() {    
	       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
	       			                  			}    
	       						   			}); 
	       						  return;	
	       					      }
	          					 if (bible_data[version1].book.equals("unv"))
	          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
	          					 else
	          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version1].book+".zip");
	          					   pupdate();
	          					   version1_download.setText(msg_erase);
	          					   bible_data[version1].downloaded=1;
	          					  version1_download.setEnabled(false);
	          					bible_data[version1].lversion=bible_data[version1].nversion;//save version
	          					SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
	          					 settings.edit()
	          			       	.putString(bible_data[version1].book+"_ver", bible_data[version1].lversion)
	          			       	.apply();
	          				   }
	          				  });
	        			 }//check update
	        			 else
	        			 {
	        				 if (bible_data[version1].book.equals("unv"))
	        					 version1_download.setEnabled(false);
	        				 version1_download.setText(msg_erase);
	        				 version1_download.setOnClickListener(new Button.OnClickListener() {
	            				   public void onClick(View v) {
	            					   	  if (db1==db)
	            					   		  			db1=null;
	            					        if (db1!=null)
	            					        		db1.close();
	            					   		(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".db")).delete();
	            					   	(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".zip")).delete();
	            					   	AlertDialog gokDialog = okDialog(msg_erase+"  "+bible_data[version1].cname+" Completed",msg_erase+"  "+bible_data[version1].cname+" Completed",v.getContext());
	                    	        	  gokDialog.show();
	                    	        	  bible_data[version1].downloaded=0;
	                    	        	  version1_download.setText(msg_download);
	                    	        	  version1_download.setEnabled(false);
	            				   }
	            				  });
	        			 }
        			 }
        			 else
        			 {
        				 version1_download.setText("");
        				 version1_download.setEnabled(false);
        			 }
        			 if (version2>=0 &&version2<bible_data.length&& bible_data[version2].can_download )
        			 {
        				 version2_download.setEnabled(true);
	        			 if ( bible_data[version2].downloaded==0)
	        			 {
	        				 version2_download.setText(msg_download);
	        				 if (disk_size<26214400)//25M
	        				 {
	        					 version2_download.setEnabled(false);
	        				 }
	        				 version2_download.setOnClickListener(new Button.OnClickListener() {
		          				   public void onClick(View v) {
		          					   get_ftp gf=new get_ftp(v.getContext(),myapp);
		          					 if (bible_data[version2].book.equals("unv"))
	          					   		{
		          						get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
		          						get_ftp.dbpath=BIBLE_DB_File;
	          					   		}
	          					   else
	          					   		{
	          						   get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
	          						   get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".db";
	          					   		}
		          					   if (!web_call.chkConnectionStatus())
		       					      {
		       						   mHandler.post(new Runnable() {    
		       			                   public void run() {    
		       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
		       			                   }    
		       			               }); 
		       						  return;	
		       					      }
		          					 if (bible_data[version2].book.equals("unv"))
		          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
		          					 else
		          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version2].book+".zip");
		          					   pupdate();
		          					   version2_download.setText(msg_erase);
		          					   bible_data[version2].downloaded=1;
		          					  version2_download.setEnabled(false);
		          					 bible_data[version2].lversion=bible_data[version2].nversion;//save version
		          					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
		          					 settings.edit()
		          			       	.putString(bible_data[version2].book+"_ver", bible_data[version2].lversion)
		          			       	.apply();
		          				   }
		          				  });
	        			 }
	        			 else if ( !bible_data[version2].nversion.equals(bible_data[version2].lversion)&&disk_size> 8388608)//check update
	        			 {
	        				 version2_download.setText(msg_upgrade);
	        				 version2_download.setOnClickListener(new Button.OnClickListener() {
	          				   public void onClick(View v) {
	          					 if (db2==db)
					   		  			db2=null;
	          					 if (db2!=null)
	          						 db2.close();
	          					 get_ftp gf=new get_ftp(v.getContext(),myapp);
		          					if (bible_data[version2].book.equals("unv"))
	      					   			{
		          							db.close();
		          							// (new File(BIBLE_DB_File)).delete();
		          							get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
		          							get_ftp.dbpath=BIBLE_DB_File;
	      					   			}
		          					else
		          						{
		          						 //(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".db")).delete();
			          					 (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".zip")).delete();
			          					get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
			          					get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".db";
		          						}
	          					   if (!web_call.chkConnectionStatus())
	       					      {
	       						   mHandler.post(new Runnable() {    
	       			                   public void run() {    
	       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
	       			                   }    
	       			               }); 
	       						  return;	
	       					      }
	          					 if (bible_data[version2].book.equals("unv"))
		          						gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
		          				 else
		          					 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version2].book+".zip");
	          					   pupdate();
	          					   version2_download.setText(msg_erase);
	          					   bible_data[version2].downloaded=1;
	          					  version2_download.setEnabled(false);
	          					bible_data[version2].lversion=bible_data[version2].nversion;//save version
	          					SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
	          					 settings.edit()
	          			       	.putString(bible_data[version2].book+"_ver", bible_data[version2].lversion)
	          			       	.apply();
	          				   }
	          				  });
	        			 }
	        			 else
	        			 {
	        				 if (bible_data[version2].book.equals("unv")) 
	        					 version2_download.setEnabled(false);
	        				 version2_download.setText(msg_erase);
	        				 version2_download.setOnClickListener(new Button.OnClickListener() {
	            				   public void onClick(View v) {
	            					   	  if (db2==db)
	            					   		  			db2=null;
	            					        if (db2!=null)
	            					        		db2.close();
	            					      (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".db")).delete();
	            					   	(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".zip")).delete();
	            					   	AlertDialog gokDialog = okDialog(msg_erase+"  "+bible_data[version2].cname+" Completed",msg_erase+"  "+bible_data[version2].cname+" Completed",v.getContext());
	                    	        	  gokDialog.show();
	                    	        	  bible_data[version2].downloaded=0;
	                    	        	  version2_download.setText(msg_download);
	                    	        	  version2_download.setEnabled(false);
	            				   }
	            				  });
	        			 }
        			 }
        			 else
        			 {
        				 version2_download.setText("");
        				 version2_download.setEnabled(false);
        			 }
        			 //select versions
        			 /******/
        			 spin_version1=(Spinner) gsetupDialog.findViewById(R.id.spin_version1);
        			 spin_version2=(Spinner) gsetupDialog.findViewById(R.id.spin_version2);
        			 String []ver_list=new String[bible_data.length+1];
        			 for (int i=0;i<bible_data.length;i++)
        			 {
        				 if (bible_data[i].downloaded==1)
        					 ver_list[i+1]=bible_data[i].cname+"(Local)";
        				 else
        					 ver_list[i+1]=bible_data[i].cname+"(Net)";
        			 }
        			 ver_list[0]="select a bible";
        			 ArrayAdapter<String> adapter_ver = new ArrayAdapter<String>(now_context, android.R.layout.simple_list_item_1,ver_list);
        			 adapter_ver.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        			 spin_version1.setAdapter(adapter_ver);
        			 spin_version2.setAdapter(adapter_ver);
        			 spin_version1.setSelection(version1+1);
        			 spin_version2.setSelection(version2+1);
        			 spin_version1.setOnItemSelectedListener(new Spinner.OnItemSelectedListener(){
        			 public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id){
        		               	version1=position-1;
        		               	if (db1==db)
			   		  					db1=null;
        		               	if (db1!=null)
        		               		db1.close();
        		               	if (version1<0) version1=0;
        		               	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
        		               	settings.edit()
        		               	.putString("version1", ""+version1)
        		               	.apply();
		        	        			 if (version1>=0 && bible_data[version1].can_download )
		        	        			 {
		        	        				 version1_download.setEnabled(true);
		        		        			 if ( bible_data[version1].downloaded==0)
		        		        			 {
		        		        				 version1_download.setText(msg_download);
		        		        				 if (disk_size<26214400)//25M
		        		        				 {
		        		        					 version1_download.setEnabled(false);
		        		        				 }
		        		        				 version1_download.setOnClickListener(new Button.OnClickListener() {
		        		          				   public void onClick(View v) {
		        		          					   get_ftp gf=new get_ftp(v.getContext(),myapp);
		        		          					 if (bible_data[version1].book.equals("unv"))
			     	          					   		{
		        		          						get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
		        		          						get_ftp.dbpath=BIBLE_DB_File;
			     	          					   		}
			     	          					   else
			     	          					   		{
			     	          						   get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
			     	          						   get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".db";
			     	          					   		}
		        		          					   if (!web_call.chkConnectionStatus())
		        		       					      {
		        		       						   mHandler.post(new Runnable() {    
		        		       			                   public void run() {    
		        		       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
		        		       			                   }    
		        		       			               }); 
		        		       						  return;	
		        		       					      }
		        		          					 if (bible_data[version1].book.equals("unv"))
		        			          						gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
		        			          				 else
		        			          					 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version1].book+".zip");
		        		          					   pupdate();
		        		          					   version1_download.setText(msg_erase);
		        		          					   bible_data[version1].downloaded=1;
		        		          					  version1_download.setEnabled(false);
		        		          					  bible_data[version1].lversion=bible_data[version1].nversion;//save version
		        		          					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
		        		          					 settings.edit()
		        		          			       	.putString(bible_data[version1].book+"_ver", bible_data[version1].lversion)
		        		          			       	.apply();
		        		          				   }
		        		          				  });
		        		        			 }
		        		        			 else if ( !bible_data[version1].nversion.equals(bible_data[version1].lversion)&&disk_size> 8388608)//check update
		        		        			 {
		        		        				 version1_download.setText(msg_upgrade);
		        		        				 version1_download.setOnClickListener(new Button.OnClickListener() {
		        		          				   public void onClick(View v) {
		        		          					 if (db1==db)
		        						   		  			db1=null;
		        		          					 if (db1!=null)
		        		          						 db1.close();
		        		          					get_ftp gf=new get_ftp(v.getContext(),myapp);
		        		          					if (bible_data[version1].book.equals("unv"))
			              					   			{
			        	          							db.close();
			        	          							// (new File(BIBLE_DB_File)).delete();
			        	          							get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
			        	          							get_ftp.dbpath=BIBLE_DB_File;
			              					   			}
			        	          					else
			        	          						{
			        	          						//(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".db")).delete();
			        		          					 (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".zip")).delete();
			        		          					get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".zip";
			        		          					get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".db";
			        	          						}
		        		          					   if (!web_call.chkConnectionStatus())
		        		       					      {
		        		       						   mHandler.post(new Runnable() {    
		        		       			                   public void run() {    
		        		       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
		        		       			                   }    
		        		       			               }); 
		        		       						  return;	
		        		       					      }

		        			          				if (bible_data[version1].book.equals("unv"))
		        			          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
		        			          				else
		        			          					gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version1].book+".zip");
		        		          					   pupdate();
		        		          					   version1_download.setText(msg_erase);
		        		          					   bible_data[version1].downloaded=1;
		        		          					  version1_download.setEnabled(false);
		        		          					 bible_data[version1].lversion=bible_data[version1].nversion;//save version
		        		          					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
		        		          					 settings.edit()
		        		          			       	.putString(bible_data[version1].book+"_ver", bible_data[version1].lversion)
		        		          			       	.apply();
		        		          				   }
		        		          				  });
		        		        			 }
		        		        			 else
		        		        			 {
		        		        				 if (bible_data[version1].book.equals("unv")) 
		        		        					 version1_download.setEnabled(false);
		        		        				 version1_download.setText(msg_erase);
		        		        				 version1_download.setOnClickListener(new Button.OnClickListener() {
		        		            				   public void onClick(View v) {
		        		            					   	  if (db1==db)
		        		            					   		  			db1=null;
		        		            					        if (db1!=null)
		        		            					        		db1.close();
		        		            					   		(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".db")).delete();
		        		            					   	(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version1].book+".zip")).delete();
		        		            					   	AlertDialog gokDialog = okDialog(msg_erase+"  "+bible_data[version1].cname+" Completed",msg_erase+"  "+bible_data[version1].cname+" Completed",v.getContext());
		        		                    	        	  gokDialog.show();
		        		                    	        	  bible_data[version1].downloaded=0;
		        		                    	        	  version1_download.setText(msg_download);
		        		                    	        	  version1_download.setEnabled(false);
		        		            				   }
		        		            				  });
		        		        			 }
		        	        			 }
		        	        			 else
		        	        			 {
		        	        				 version1_download.setText("");
		        	        				 version1_download.setEnabled(false);
		        	        			 }
        				             }
        				            public void onNothingSelected(AdapterView<?> arg0) {
        				            }
        		        });
        			 spin_version2.setOnItemSelectedListener(new Spinner.OnItemSelectedListener(){
            			 public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id){
            		               	version2=position-1;
            		               	if (db2==db)
					   		  				db2=null;
            		               	if (db2!=null)
            		               		db2.close();
            		               	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            		               	settings.edit()
            		               	.putString("version2", ""+version2)
            		               	.apply();
            		                if (version2>=0 && bible_data[version2].can_download )
            	        			 {
            	        				 version2_download.setEnabled(true);
            		        			 if ( bible_data[version2].downloaded==0)
            		        			 {
            		        				 version2_download.setText(msg_download);
            		        				 if (disk_size<26214400)//25M
	        		        				 	{
	        		        					 	version2_download.setEnabled(false);
	        		        				 	}
            		        				 version2_download.setOnClickListener(new Button.OnClickListener() {
            			          				   public void onClick(View v) {
            			          					   get_ftp gf=new get_ftp(v.getContext(),myapp);
            			          					 if (bible_data[version2].book.equals("unv"))
            		          					   		{
            			          						get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
            			          						get_ftp.dbpath=BIBLE_DB_File;
            		          					   		}
            		          					   else
            		          					   		{
            		          						 get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
            		          						get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".db";
            		          					   		}
            			          					   if (!web_call.chkConnectionStatus())
            			       					      {
            			       						   mHandler.post(new Runnable() {    
            			       			                   public void run() {    
            			       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
            			       			                   }    
            			       			               }); 
            			       						  return;	
            			       					      }
            			          					 if (bible_data[version2].book.equals("unv"))
            			          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
            			          					 else
            			          						 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version2].book+".zip");
            			          					   pupdate();
            			          					   version2_download.setText(msg_erase);
            			          					   bible_data[version2].downloaded=1;
            			          					  version2_download.setEnabled(false);
            			          					 bible_data[version2].lversion=bible_data[version2].nversion;//save version
            			          					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            			          					 settings.edit()
            			          			       	.putString(bible_data[version2].book+"_ver", bible_data[version2].lversion)
            			          			       	.apply();
            			          				   }
            			          				  });
            		        			 }
            		        			 else if ( !bible_data[version2].nversion.equals(bible_data[version2].lversion)&&disk_size> 8388608)//check update
            		        			 {
            		        				 version2_download.setText(msg_upgrade);
            		        				 version2_download.setOnClickListener(new Button.OnClickListener() {
            		          				   public void onClick(View v) {
            		          					 if (db2==db)
            						   		  			db2=null;
            		          					 if (db2!=null)
            		          						 db2.close();
            		          					 get_ftp gf=new get_ftp(v.getContext(),myapp);
            			          					if (bible_data[version2].book.equals("unv"))
            		      					   			{
            			          							db.close();
            			          							// (new File(BIBLE_DB_File)).delete();
            			          							get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
            			          							get_ftp.dbpath=BIBLE_DB_File;
            		      					   			}
            			          					else
            			          						{
            			          						// (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".db")).delete();
            				          					 (new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".zip")).delete();
            				          					get_ftp.path=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".zip";
            				          					get_ftp.dbpath=LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".db";
            			          						}
            		          					   if (!web_call.chkConnectionStatus())
            		       					      {
            		       						   mHandler.post(new Runnable() {    
            		       			                   public void run() {    
            		       			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
            		       			                   }    
            		       			               }); 
            		       						  return;	
            		       					      }
            		          					 if (bible_data[version2].book.equals("unv"))
            			          						gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+"little.zip");
            			          				 else
            			          					 gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_"+DB_PRE+bible_data[version2].book+".zip");
            		          					   pupdate();
            		          					   version2_download.setText(msg_erase);
            		          					   bible_data[version2].downloaded=1;
            		          					  version2_download.setEnabled(false);
            		          					bible_data[version2].lversion=bible_data[version2].nversion;//save version
            		          					SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            		          					 settings.edit()
            		          			       	.putString(bible_data[version2].book+"_ver", bible_data[version2].lversion)
            		          			       	.apply();
            		          				   }
            		          				  });
            		        			 }
            		        			 else
            		        			 {
            		        				 if (bible_data[version2].book.equals("unv")) 
            		        					 version2_download.setEnabled(false);
            		        				 version2_download.setText(msg_erase);
            		        				 version2_download.setOnClickListener(new Button.OnClickListener() {
            		            				   public void onClick(View v) {
            		            					   	  if (db2==db)
            		            					   		  			db2=null;
            		            					        if (db2!=null)
            		            					        		db2.close();
            		            					   		(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".db")).delete();
            		            					   	(new File(LOCAL_DIR+"bible_"+DB_PRE+"_"+bible_data[version2].book+".zip")).delete();
            		            					   	AlertDialog gokDialog = okDialog(msg_erase+"  "+bible_data[version2].cname+" Completed",msg_erase+"  "+bible_data[version2].cname+" Completed",v.getContext());
            		                    	        	  gokDialog.show();
            		                    	        	  bible_data[version2].downloaded=0;
            		                    	        	  version2_download.setText(msg_download);
            		                    	        	  version2_download.setEnabled(false);
            		            				   }
            		            				  });
            		        			 }
            	        			 }
            	        			 else
            	        			 {
            	        				 version2_download.setText("");
            	        				 version2_download.setEnabled(false);
            	        			 }
            				             }
            				            public void onNothingSelected(AdapterView<?> arg0) {
            				            }
            		        });
        			 /******/
        			 //
        		    if (parsing_local)
        			 {
        		    	if (lparsing_version.equals(parsing_version)||disk_size<57286400)
        		    	{
	        				  parsing_download.setText(msg_parsing_erase);
	        				  parsing_download.setOnClickListener(new Button.OnClickListener() {
	          				   public void onClick(View v) {
	          					 db_parsing.close();
	          					    (new File(LOCAL_DIR+DB_PRE+"parsing.db")).delete();
	          					   	(new File(LOCAL_DIR+DB_PRE+"parsing.zip")).delete();
	          					  AlertDialog gokDialog = okDialog(msg_parsing_erase+" Completed",msg_parsing_erase+"完成",v.getContext());
	              	        	  gokDialog.show();
	              	        	parsing_local=false;
	              	        	parsing_download.setText(msg_parsing_download);
	              	        	parsing_download.setEnabled(false);
          				   }
          				  });
        		    	}//upgrade parsing
        		    	else
        		    	 {
    	        				  parsing_download.setText(msg_parsing_upgrade);
    	        				  if (disk_size<57286400)//50M
 		        				 {
    	        					  parsing_download.setEnabled(false);
 		        				 }
    	        				  parsing_download.setOnClickListener(new Button.OnClickListener() {
    	          				   public void onClick(View v) {
    	          					 db_parsing.close();
    	          					   // (new File(LOCAL_DIR+DB_PRE+"parsing.db")).delete();
    	          					   	(new File(LOCAL_DIR+DB_PRE+"parsing.zip")).delete();
    	              	        	parsing_local=false;
    	              	        	get_ftp gf=new get_ftp(v.getContext(),myapp);
    	              	        	get_ftp.path=LOCAL_DIR+DB_PRE+"parsing.zip";
    	              	        	get_ftp.dbpath=LOCAL_DIR+DB_PRE+"parsing.db";
    	        					   if (!web_call.chkConnectionStatus())
    	        					      {
    	        						   mHandler.post(new Runnable() {    
    	        			                   public void run() {    
    	        			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
    	        			                   }    
    	        			               }); 
    	        						   return;
    	        					      }
    	        					   if (gbcode==0)
    	        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_parsing.zip");
    	        					   else if (gbcode==1)
    	        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_gb_parsing.zip");
    	        					   pupdate();
    	        					   parsing_download.setText(msg_parsing_erase);
    	        					   parsing_download.setEnabled(false);
    	        					   parsing_local=true;
    	        					   lparsing_version=parsing_version;
    	        					   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
    	         					  settings.edit()
    	         					  .putString("lparsing_version",parsing_version )
    	         					  .apply();
              				   }
              				  });
            		    	}	
        			 }
        			 else
        			 {
        				 if (disk_size<157286400)//150M
	        			 {
        					  parsing_download.setEnabled(false);
	        			 }
        				 parsing_download.setOnClickListener(new Button.OnClickListener() {
        				   public void onClick(View v) {
        					   get_ftp gf=new get_ftp(v.getContext(),myapp);
        					   get_ftp.path=LOCAL_DIR+DB_PRE+"parsing.zip";
        					   get_ftp.dbpath=LOCAL_DIR+DB_PRE+"parsing.db";
        					   if (!web_call.chkConnectionStatus())
        					      {
        						   mHandler.post(new Runnable() {    
        			                   public void run() {    
        			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
        			                   }    
        			               }); 
        						return;
        					      }
        					   if (gbcode==0)
        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_parsing.zip");
        					   else if (gbcode==1)
        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_gb_parsing.zip");
        					   pupdate();
        					   parsing_download.setText(msg_parsing_erase);
        					   parsing_download.setEnabled(false);
        					   parsing_local=true;
        					   lparsing_version=parsing_version;
        					   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
	         					  settings.edit()
	         					  .putString("lparsing_version",parsing_version )
	         					  .apply();
        					    
        				   }
        				  });
        				 
        				
        			 }
        			if (comment_local)
        			 {
	        				if (lcomment_version.equals(comment_version)||disk_size<10485760)
	        		    	{
	        				 comment_download.setText(msg_comment_erase);
	        				 comment_download.setOnClickListener(new Button.OnClickListener() {
	            				   public void onClick(View v) {
	            					   db_comment.close();
	            					   		(new File(LOCAL_DIR+DB_PRE+"comment.db")).delete();
	            					   	(new File(LOCAL_DIR+DB_PRE+"comment.zip")).delete();
	            					   	AlertDialog gokDialog = okDialog(msg_comment_erase+" Completed",msg_comment_erase+"完成",v.getContext());
	                    	        	  gokDialog.show();
	                    	        	  comment_local=false;
	                    	        	  comment_download.setText(msg_comment_download);
	                    	        	  comment_download.setEnabled(false);
	            				   }
	            				  });
	        		    	}
	        				else//upgrade comment
	        				{
		        				 comment_download.setText(msg_comment_upgrade);
		        				 if (disk_size<10485760)//10M
			        			 {
		        					 comment_download.setEnabled(false);
			        			 }
		        				 comment_download.setOnClickListener(new Button.OnClickListener() {
		            				   public void onClick(View v) {
		            					   db_comment.close();
		            					   //	(new File(LOCAL_DIR+DB_PRE+"comment.db")).delete();
		            					   	(new File(LOCAL_DIR+DB_PRE+"comment.zip")).delete();
		                    	        	  get_ftp gf=new get_ftp(v.getContext(),myapp);
		                    	        	  get_ftp.path=LOCAL_DIR+DB_PRE+"comment.zip";
		                    	        	  get_ftp.dbpath=LOCAL_DIR+DB_PRE+"comment.db";
		               					   if (!web_call.chkConnectionStatus())
		               					   			{
		            						   mHandler.post(new Runnable() {    
		            			                   public void run() {    
		            			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
		            			                   }    
		            						   		}); 
		            						   	return;	
		               					   			}
		               					   if (gbcode==0)
		               						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_comm.zip");
		               					   else if (gbcode==1)
		               						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_gb_comm.zip");
		               					   pupdate();
		               					   comment_download.setText(msg_comment_erase);
		               					   comment_download.setEnabled(false);
		               					   comment_local=true;
		               					lcomment_version=comment_version;
		               					SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
			         					  settings.edit()
			         					  .putString("lcomment_version",comment_version )
			         					  .apply();
			         					  
		            				   }
		            				  });
		        		    	}
	        					
        			 }
        			 else
        			 {
        				 if (disk_size<31457280)//30M
	        			 {
        					 comment_download.setEnabled(false);
	        			 }
        				 comment_download.setOnClickListener(new Button.OnClickListener() {
        				   public void onClick(View v) {
        					   get_ftp gf=new get_ftp(v.getContext(),myapp);
        					   get_ftp.path=LOCAL_DIR+DB_PRE+"comment.zip";
        					   get_ftp.dbpath=LOCAL_DIR+DB_PRE+"comment.db";
        					   if (!web_call.chkConnectionStatus())
     					      {
     						   mHandler.post(new Runnable() {    
     			                   public void run() {    
     			                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
     			                   }    
     			               }); 
     						  return;	
     					      }
        					   if (gbcode==0)
        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_comm.zip");
        					   else if (gbcode==1)
        						   gf.execute("https://ftp.fhl.net/FHL/COBS/data/bible_gb_comm.zip");
        					   pupdate();
        					   comment_download.setText(msg_comment_erase);
        					   comment_download.setEnabled(false);
        					   comment_local=true;
        					   lcomment_version=comment_version;
        					   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
	         					  settings.edit()
	         					  .putString("lcomment_version",comment_version )
	         					  .apply();
        				   }
        				  });

        			 }
        			 stop_setup.setOnClickListener(new Button.OnClickListener() {
        				   public void onClick(View v) {
        					   gsetupDialog.dismiss();
        					      if (rmode==2)
        				   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        					       else if (rmode==1)
        				   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        					       else
        				   	  			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        					   if (smode==1)
        					   {
        						     in_search=false;
        		         		  bot_search.setText(msg_go_search);  
         			       	   query_db();
        					   }
        				   }
        				  });
        			 if (stronged==1)
        				strongckbox.setChecked(true);
        			 else
        				strongckbox.setChecked(false);
        			   strongckbox.setOnCheckedChangeListener(new CheckBox.OnCheckedChangeListener()
        			   {
        				  public void onCheckedChanged(CompoundButton buttonView,boolean isChecked)
        				  {
        					  if (isChecked)
        						  stronged=1;
        					  else
        						  stronged=0;
        					  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
        					  settings.edit()
        					  .putString("stronged", ""+stronged)
        					  .apply();
        					  
        				  }
        			  });
        			   
        			   gsetupDialog.show(); 
        			   if (smode==1)
        			   {
        				   buttonbar.requestLayout();
        				   buttonbar.clearFocus();
        				   wv.requestFocus();
        			   }
        			   else if (smode==2)
        			   {
        				   buttonbarc.requestLayout();
        				   buttonbarc.clearFocus();
        				   wv_c.requestFocus();
        			   }
	              break;
  	         case MENU_Quit:
  	        	 db.close();
  	        	 if (db_parsing!=null) db_parsing.close();
  	        	 if (db_comment!=null) db_comment.close();
  	              finish();
  	             break;
  	       }
  	     
  	       return true;
  	 }
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
        	SharedPreferences settings=getSharedPreferences("CBOL_bible", 0);
        	if (mhist.size()<=1) //no history
        	{
        		mhist.setSize(0);
        		return true;
        	}
        	mhist.remove(0);
        	String str=mhist.remove(0);
        	//setTitle(msg_app_name+" "+msg_version+"  "+str);
        	if (str==null)
        		return super.onKeyDown(keyCode, event); 
        	String []tmp=str.split("_");
        	smode=Integer.parseInt(tmp[0].trim());
        	int ibook_pt=1;
        	try
        	{
        		ibook_pt=Integer.parseInt(tmp[1].trim());
        	}
        	catch (Exception ee)
        	{
        		ibook_pt=1;
        	}
        	if (smode==-3)
	        { 
	    	  in_search=true;
	    	  setContentView(bible);
	    	  if (bible_view_load==false||wv==null)
	    		  findViews2();
	    	   pd = ProgressDialog.show(this, "Searching", "Searching...",true,true);
	    	   pupdate();
	    	   psec=0;sec=0;
	    	   mhist.add(0,str);
     	      mhist.setSize(50);
     	    //setTitle(msg_app_name+" "+msg_version+"  "+str);
	    	  // wv.loadUrl("file:///android_asset/search.html");
	    	   wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
	    	   wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.search(tmp[1],Integer.parseInt(tmp[5]),Integer.parseInt(tmp[2]),
             		  Integer.parseInt(tmp[3]),Integer.parseInt(tmp[4]),Integer.parseInt(tmp[6])))+"\")");
	          	bot_search.setText(msg_go_text);
              pd.dismiss();
               return true;   
      	     }
        	if (smode==-4)
	        { 
        		setContentView(bible);
  	    	  if (bible_view_load==false||wv==null)
  	    		  findViews2();
  	    	   mhist.add(0,str);
   	          mhist.setSize(50);
        		wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(bible_tool.proc_ref(tmp[2].trim(),ibook_pt))+"\")"); 
        		wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
        		return true;
	        }
        	if (ibook_pt==-5)
	        { 
        		in_search=true;
        		setContentView(bible);
  	    	  if (bible_view_load==false||wv==null)
  	    		  findViews2();
  	    	   wv.loadUrl("file:///android_asset/search.html");
  	    	   bot_search.setText(msg_go_text);
  	    	   mhist.add(0,"1_-5");
     	       mhist.setSize(50);
  	    	   return true;
	        }
        	if(ibook_pt>=0)
        		book_pt=ibook_pt;
        	if (tmp.length>=3)
        	   chap=Integer.parseInt(tmp[2].trim());
        	if (tmp.length>=4)
        		sec=Integer.parseInt(tmp[3].trim());
        	if (tmp.length>=5)
        		pmode=Integer.parseInt(tmp[4].trim());
        	if (in_search)
         	{
         		  in_search=false;
         		  bot_search.setText(msg_go_search);   	    
         	}
       	 if (smode==0)
       	 	{
       		seldialog();
       	 	}
		  else if (smode==1)
		  {
			   setContentView(bible);
      	    if (!bible_view_load||wv==null)
      		   findViews2(); 
      	   		query_db();
      	  	  mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
      	     mhist.setSize(50);
		  }
		  else if (smode==2)
		  {
			      setContentView(comment);
        	   if (!comment_view_load||wv_c==null)
        		   	findViews3();  
        	   wv_c.loadUrl("file:///android_asset/wv_c.html");
        	   //mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
        	  // mhist.setSize(50);
		  }
     	   settings.edit()
				.putString("smode", ""+smode)
				.apply();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
    private  ProgressDialog pd,pdq;
   int in_audio=-1;
   static int height,width;
   public boolean in_search=false; 
   static int audio_version=-1;
   static int version1=0,version2=0;
   static Vector<String> mhist=new Vector<String>();
   boolean init_wait;
   private GestureDetector gestureDetector; 
   int smode=0;
   long checktime;
   static ProgressDialog delayDialog ;
	View select, bible,comment,select_sec,memo,sndic;
	static View buttonbar;
	static View buttonbarc;
	boolean bible_view_load=false,comment_view_load=false;
    static String str_nonet;
    static int snid;
  	int NTOT=-1;
  	int text_fcolor,text_bcolor,web_fcolor,web_bcolor;
    static CBOLbibleActivity myapp;
    SeekBar text_size;
    static version_data bible_data[]=null;
    Button button_read,ask_sel,chap_prev,chap_next,sec_prev,sec_next,go_text,bot_search,go_comm,go_hist,set_pmode,stop_setup
               ,parsing_download,comment_download,bot_setup,version1_download,version2_download,mprev,mnext,msave,mleave,go_orig;
    Spinner spin_version1,spin_version2;
    int book_pt=0;
    int chap=1, sec=0,pmode=0,vid=0;
   // int Pchap=1;
    static String parsing_version,comment_version;
    static String lparsing_version,lcomment_version;
    static int pchap=-1,psec=-1,nsec=-1,nchap=-1;
    static boolean parsing_local=false,comment_local=false;
    static int stronged=0;
    static int gbcode=0;
     static int Tsize=0;
    TextView rdic,cdic,mytitle,mmsg;
     EditText mmemo;
    static String BIBLE_DB_File;
    static SQLiteDatabase db,db_parsing,db_comment,db1,db2;
    String[] history =new String[25]; 
    static String TPE[],TPC[],NPMSG[];
    String[] ENGS={"Gen","Ex","Lev","Num","Deut","Josh","Judg","Ruth",
    		"1 Sam","2 Sam","1 Kin","2 Kin","1 Chr","2 Chr","Ezra","Neh",
    		"Esth","Job","Ps","Prov","Eccl","Song","Is","Jer","Lam","Ezek",
    		"Dan","Hos","Joel","Amos","Obad","Jon","Mic","Nah","Hab","Zeph",
    		"Hag","Zech","Mal",
    		"Matt","Mark","Luke","John","Acts","Rom","1 Cor","2 Cor","Gal",
    		"Eph","Phil","Col","1 Thess","2 Thess","1 Tim","2 Tim","Titus",
    		"Philem","Heb","James","1 Pet","2 Pet","1 John","2 John","3 John",
    		"Jude","Rev"};
    static String[] booklist;
    static String[] delem;
    static String[] chineses;
    String book;
	int book_chap[]={50,40,27,36,34,24,21,4,31,24,22,25,29,36,10,13,10,42,150,31,12,8,66,52,5,48,12,14,3,9,1,4,7,3,3,3,2,14,4,
            28,16,24,21,28,16,16,13,6,6,4,4,5,3,6,4,3,1,13,5,5,3,5,1,1,1,22};
	ListView book_select;
	ListView chap_select;
	static Context now_context;
	CheckBox strongckbox;
	ArrayAdapter<String> adapter_chap;
    web_call sproc;
    WebView wv,wv_c;
    long disk_size;
    private Handler mHandler = new Handler();
    private Handler pHandler = new Handler();
    private Handler sHandler = new Handler();
    String sntmp;
    bible_tool bt;
    static String str_enablenet;
    static String msg_chap,msg_sec,msg_comm,msg_orig,msg_translate,msg_parsing,msg_chap_song,msg_selected,msg_per
    					,msg_toomany,msg_nodata,msg_total,msg_item,msg_history,msg_goto,clear_history,msg_select_bible,
    					msg_setup,msg_text_size,msg_parsing_download,msg_comment_download,msg_parsing_erase,msg_comment_erase,
    					msg_parsing_upgrade,msg_comment_upgrade,msg_gosetup,msg_complete,msg_download,msg_erase;
    static String msg_about,msg_about_us,msg_finish,msg_version,msg_app_name,msg_fhl,msg_merge_last_sec,msg_sn,msg_memo,
    				   msg_orig_orig,msg_exp,msg_pro,msg_ana,msg_remark,msg_nodata1,msg_search_again,msg_ubs,msg_wh,
    				   msg_upgrade,dbversion,msg_two_version_fail,msg_view,msg_content,msg_go_text,msg_go_search,msg_mtime,
    				   msg_audiobible,msg_sn_verse,msg_cbdag;
    int RG,bid,eid,sorg;
    static get_url gurl;
    static String LOCAL_DIR,DB_PRE;
    static String av[],cav[];//audio bible
    static int avctl[];
    private void set_string()
    {
    	delem=getResources().getStringArray(R.array.delem);
    	booklist=getResources().getStringArray(R.array.chinesef);
    	chineses=getResources().getStringArray(R.array.chineses);
    	//audio bible
    	av=getResources().getStringArray(R.array.audiohb);
    	cav=getResources().getStringArray(R.array.audiohb_name);
    	avctl=getResources().getIntArray(R.array.audiohb_cfg);
    	msg_audiobible=getString(R.string.msg_audiobible);
    	//
    	TPE=getResources().getStringArray(R.array.TPE);
    	TPC=getResources().getStringArray(R.array.TPC);
    	NPMSG=getResources().getStringArray(R.array.NPMSG);
    	book=booklist[book_pt];
    	str_nonet=getString(R.string.nonet);
    	str_enablenet=getString(R.string.enablenet);
    	msg_chap=getString(R.string.msg_chap);
    	msg_sec=getString(R.string.msg_sec);
    	msg_mtime=getString(R.string.msg_mtime);
    	msg_comm=getString(R.string.msg_comm);
    	msg_memo=getString(R.string.msg_memo);
    	msg_orig=getString(R.string.msg_orig);
    	msg_translate=getString(R.string.msg_translate);
    	msg_parsing=getString(R.string.msg_parsing);
    	msg_chap_song=getString(R.string.msg_chap_song);
    	msg_per=getString(R.string.msg_per);
    	msg_selected=getString(R.string.msg_selected);
    	msg_toomany=getString(R.string.msg_toomany);
    	msg_nodata=getString(R.string.msg_nodata);
    	msg_total=getString(R.string.msg_total);
    	msg_item=getString(R.string.msg_item);
    	msg_history=getString(R.string.msg_history);
		msg_cbdag=getString(R.string.msg_cbdag);
    	msg_goto=getString(R.string.msg_goto);
    	msg_about=getString(R.string.msg_about);
    	msg_about_us=getString(R.string.msg_about_us);
    	msg_sn_verse=getString(R.string.sn_verse);
    	msg_finish=getString(R.string.msg_finish);
    	try {
			PackageInfo pinfo = getPackageManager().getPackageInfo(getPackageName(), 0);
			msg_version= pinfo.versionName;
		} catch (NameNotFoundException e) {
			// TODO Auto-generated catch block
			msg_version="Unknown";
			e.printStackTrace();
		} 	
    	msg_app_name=getString(R.string.app_name);
    	clear_history=getString(R.string.clear_history);
    	msg_select_bible=getString(R.string.msg_select_bible);
    	msg_fhl=getString(R.string.msg_fhl);
    	msg_sn=getString(R.string.msg_sn);
    	msg_orig_orig=getString(R.string.msg_orig_orig);
    	msg_exp=getString(R.string.msg_exp);
    	msg_pro=getString(R.string.msg_pro);
    	msg_ana=getString(R.string.msg_ana);
    	msg_remark=getString(R.string.msg_remark);
    	msg_merge_last_sec=getString(R.string.msg_merge_last_sec);
    	msg_nodata1=getString(R.string.msg_nodata1);
    	msg_search_again=getString(R.string.msg_search_again);
    	msg_ubs=getString(R.string.msg_ubs);
    	msg_wh=getString(R.string.msg_wh);
    	msg_text_size=getString(R.string.text_size);
    	msg_setup=getString(R.string.msg_setup);
    	msg_complete=getString(R.string.msg_complete);
    	msg_parsing_download=getString(R.string.parsing_download);
    	msg_comment_download=getString(R.string.comment_download);
    	msg_parsing_erase=getString(R.string.parsing_erase);
    	msg_comment_erase=getString(R.string.comment_erase);
    	msg_parsing_upgrade=getString(R.string.parsing_upgrade);
    	msg_comment_upgrade=getString(R.string.comment_upgrade);
    	msg_gosetup=getString(R.string.msg_gosetup);
    	msg_download=getString(R.string.download);
    	msg_erase=getString(R.string.erase);
    	msg_upgrade=getString(R.string.upgrade);
    	msg_two_version_fail=getString(R.string.msg_two_version_fail);
    	msg_view=getString(R.string.msg_view);
    	msg_content=getString(R.string.msg_content);
    	dbversion=getString(R.string.dbversion);
    	msg_go_text=getString(R.string.go_text);
    	msg_go_search=getString(R.string.search_bot);
    	
    }
    private AlertDialog gaboutDialog(String title,String message){
    	AlertDialog.Builder builder = new AlertDialog.Builder(CBOLbibleActivity.this);
       builder.setTitle(title);
       LinearLayout layout = new LinearLayout(this);
     	layout.setOrientation(LinearLayout.VERTICAL);
     	 final TextView tx = new TextView(this);
     	 tx.setLinksClickable(true);
     	 tx.setAutoLinkMask(Linkify.WEB_URLS);
     	  tx.setText(msg_app_name+" "+msg_version+"\n\n"+msg_fhl);
     	   layout.addView(tx);
     	           builder.setView(layout);

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {

            public void onClick(DialogInterface dialog, int which) {
                
            }
        });
     return builder.create();
}
    public void sndic_search(String mtmp,int tmpsnid)
    {
    	 setContentView(bible);
   	  if (bible_view_load==false||wv==null)
   		  findViews2();
   	  in_search=true;
   	   wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
   	   wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.search(mtmp,tmpsnid,0,0,0,1))+"\")");
         bot_search.setText(msg_go_text);
    }
    private AlertDialog okDialog(String title,String message,Context contxt){
    	AlertDialog.Builder builder = new AlertDialog.Builder(contxt);
       builder.setTitle(title);
       LinearLayout layout = new LinearLayout(this);
     	layout.setOrientation(LinearLayout.VERTICAL);
     	 final TextView tx = new TextView(this);
     	 tx.setLinksClickable(true);
     	  tx.setText(msg_app_name+" "+msg_version+"\n\n"+message);
     	   layout.addView(tx);
     	           builder.setView(layout);

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {

            public void onClick(DialogInterface dialog, int which) {
            }
        });
     return builder.create();
}
    public  void restart()
    {
    	Intent intent = getIntent();
    	finish();
    	startActivity(intent);
    }
    class bSelectedListener implements OnItemClickListener
    {  	  
    	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3)  
        {  
            book=booklist[arg2];
            book_pt=arg2;
            b_select.setFocusable(false);
            TextView sel_msg= (TextView) selectDialog.findViewById(R.id.sel_msg);
            sel_msg.setText(msg_selected+book);
            String[] chaplist=new String[book_chap[arg2]];
            for (int i=0;i<book_chap[arg2];i++)
            		if (book_pt==18)
                		  chaplist[i]=(i+1)+msg_chap_song;
                	  else
                		  chaplist[i]=(i+1)+msg_chap;
        	 adapter_chap = new ArrayAdapter<String>(now_context, android.R.layout.simple_list_item_1,chaplist);  
        	 c_select.setAdapter(adapter_chap);
          if (chap>=1 && chap<=book_chap[book_pt])
            	c_select.setSelection(chap-1);
        	 c_select.setOnItemClickListener(new cSelectedListener());
        	 c_select.setVisibility(View.VISIBLE);
        	 c_select.setTextFilterEnabled(true);
        	 c_select.setChoiceMode( ListView.CHOICE_MODE_SINGLE );
        }  
  
        public void onNothingSelected(AdapterView<?> arg0) {
        	if (smode==0) smode=1;
        	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
           	settings.edit()
           	.putString("smode", ""+smode)
           	.apply();
        }

    }

    class cSelectedListener implements OnItemClickListener{  
    	  
        public void onNothingSelected(AdapterView<?> arg0) { 
        	if (smode==0) smode=1;
        	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
           	settings.edit()
           	.putString("smode", ""+smode)
           	.apply();
        }
		
		  public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {
			  int achap=arg2+1;
				     chap=arg2+1;
				     SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
		        	settings.edit()
      				.putString("chap", ""+chap)
      				.apply();
			c_select.setFocusable(false);
			TextView sel_msg= (TextView) selectDialog.findViewById(R.id.sel_msg);
			if (book_pt==18)
				sel_msg.setText(msg_selected+book+msg_per+achap+msg_chap_song);
			else
				sel_msg.setText(msg_selected+book+msg_per+achap+msg_chap);

			   String query="select A.sec from nstrunv as A,main where A.engs=main.engs and main.id="+(book_pt+1)+ " and A.chap="+chap+" order by A.id desc limit 1";
  	 	     Cursor cursor = db.rawQuery(query, null);
  	 	      int sec_cnt=10;
  	 	     	if (cursor.getCount()>0)
  	 	     		{
  	 	     		cursor.moveToFirst();
  	 	     	   sec_cnt=cursor.getInt(0);
  	 	     		}
  	 	     		cursor.close();
  	 	     		String seclist[]=new String[sec_cnt];
  	 	     	   for (int i=0;i<sec_cnt;i++)
  	            	if (book_pt==18)
  	          		  seclist[i]=(i+1)+msg_sec;
  	          	  else
  	          		  seclist[i]=(i+1)+msg_sec;
  	 	     	 ArrayAdapter<String> adapter_sec = new ArrayAdapter<String>(now_context, android.R.layout.simple_list_item_1,seclist);  
  	        	 s_select.setAdapter(adapter_sec);

		   }
        }  
    class sSelectedListener implements OnItemClickListener{  
  	  
        public void onNothingSelected(AdapterView<?> arg0) { 
        	if (smode==0)
        		smode=1;
        	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
           	settings.edit()
           	.putString("smode", ""+smode)
           	.apply();
          }
		
		  public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {
			sec=arg2+1;
			TextView sel_msg= (TextView) selectDialog.findViewById(R.id.sel_msg);
			if (book_pt==18)
				sel_msg.setText(msg_selected+book+msg_per+chap+msg_chap_song+sec+msg_sec);
			else
				sel_msg.setText(msg_selected+book+msg_per+chap+msg_chap+sec+msg_sec);
			SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
           	settings.edit()
           	.putString("sec", ""+sec)
           	.apply();
           	settings.edit()
           	.putString("smode", ""+smode)
           	.apply();
           	settings.edit()
           	.putString("book_pt", ""+book_pt)
           	.apply();
           	settings.edit()
           	.putString("pmode", ""+pmode)
           	.apply();
         if (smode==2)
           	{
        	    if (net1_verse==null||net1_verse[0].chap!=chap||!net1_verse[0].engs.equals(ENGS[book_pt]))
	  			{
	  				show_flag=false;
	  				query_db();
	  			}
	           	setContentView(comment);
				if (!comment_view_load||wv_c==null)
	 		   	findViews3();
				if (sproc==null)
					sproc=new web_call(wv_c,cdic,db);
				wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
                wv_c.loadUrl("javascript:setover();");
				wv_c.requestFocus();
           	}
         else
        	 rbible();
			selectDialog.cancel();
			selectDialog=null;
		   }
        }  
    int wv_ok=0,wv_cnt=0;
    String ptmm; 
    boolean loadingFinished2 = true;
    private void findViews2()
    {
    	ask_sel=(Button)findViewById(R.id.go_sel);
    	chap_prev=(Button)findViewById(R.id.prev_chap);
    	chap_next=(Button)findViewById(R.id.next_chap);
    	bot_search=(Button)findViewById(R.id.bot_search);
    	go_comm=(Button)findViewById(R.id.go_comm);
    	go_orig=(Button)findViewById(R.id.go_orig);
    	go_hist=(Button)findViewById(R.id.go_hist);
    	buttonbar=(LinearLayout)findViewById(R.id.buttonbar);
    	buttonbar.setVisibility(View.VISIBLE);
    	buttonbar.clearFocus();
     	if (wv==null)
     	{
     		wv = (WebView) findViewById(R.id.bible_v);
     		wv.getSettings().setJavaScriptEnabled(true); 
     		wv.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
     		//wv.setWebChromeClient(new WebChromeClient());
     		wv.setWebViewClient(new WebViewClient() {
     		   @Override
     		   public boolean shouldOverrideUrlLoading(WebView view, String urlNewString) {
     			   while (!loadingFinished2)
     			   {
     				   try
     				   {
     					   Thread.sleep(100);
     				   }
     				   catch(Exception ee)
     				   {   
     				   }
     			   }
     		   loadingFinished2 = false;
     		   view.loadUrl(urlNewString);
     		   return true;
     		   }

     		   @SuppressWarnings("unused")
			public void onPageStarted(WebView view, String url) {
     		        loadingFinished2 = false;
     		    }
     		   @Override
     		   public void onPageFinished(WebView view, String url) {
     		          loadingFinished2 = true;
     		    }
     		});
     	   wv.getSettings().setSupportZoom(true);
     	   wv.getSettings().setBuiltInZoomControls(true);  
     	   wv.getSettings().setDomStorageEnabled(true);
     	   wv.setBackgroundColor(web_bcolor);
     	   setZoomControlGone(wv);
     	}
    	ask_sel.setOnClickListener(do_go_sel);
      chap_prev.setOnClickListener(do_chap_prev);
      chap_next.setOnClickListener(do_chap_next);
      bot_search.setOnClickListener(do_search);
      go_comm.setOnClickListener(do_go_comm);
      go_orig.setOnClickListener(do_go_comm);
      go_hist.setOnClickListener(do_go_hist);
      bt =new bible_tool();
      if (sproc==null)
    	  sproc=new web_call(wv,rdic,db);
      wv.getSettings().setDefaultFontSize(Tsize);
      /************/
      wv.requestFocus(View.FOCUS_DOWN);
      wv.setOnTouchListener(new View.OnTouchListener()
       {
          public boolean onTouch(View v, MotionEvent event)
          {
              switch (event.getAction())
              {
                  case MotionEvent.ACTION_DOWN:
                  case MotionEvent.ACTION_UP:
                      if (!v.hasFocus())
                      {
                          v.requestFocus();
                      } 
                      break;
              }
              return false;
          }
       });    
       /************/
      wv.addJavascriptInterface(new Object() {
    	  @JavascriptInterface
		public void sn(String msg,int npt) {
         	 sntmp=msg;
         	 snid=npt;
			  get_url.data =null;
         	 mHandler.post(new Runnable() {    
                  public void run() {   
                	  sndic = inflater.inflate(R.layout.sndic, null, false);
					  /*****
					  gurl=new get_url();
					  new Thread() {
						  public void run() {
							  URL url = null;
							  URLConnection urlConnection;
							  String data = null;
							  String burl="";
							  if (NTOT == 1) {
								  burl = "https://bible.fhl.net/json/sbdag.php?gb=" + gbcode + "&k=" + sntmp;
								  String content;
								  try {
									  url = new URL(burl);
									  urlConnection = url.openConnection();
									  urlConnection.setAllowUserInteraction(false);
									  BufferedReader br = new BufferedReader(
											  new InputStreamReader(
													  urlConnection.getInputStream(), "utf-8"));
									  data = "";
									  while ((content = br.readLine()) != null)
										  data = data + content + "\n";
									  br.close();
								  } catch (Exception e) {
									  data = "Error in get_url===" + e.toString() + burl;
								  }
								  get_url.data = data;
							  }
							  else get_url.data ="";
						  }
					  }.start();

					  int cnt=0;
					  try {
						  while (get_url.data == null && cnt<=500) {
						  	Thread.sleep(100);
						  	cnt=cnt+100;
						  }
					  }
					  catch(Exception e){};
					   ****/
					 psndic snDialog = new psndic(CBOLbibleActivity.this, sndic, "" + sntmp, snid, sproc.sn(sntmp, snid));
                  }    
              }); 
          }
    	  @JavascriptInterface
		public void set_network() {

           	 mHandler.post(new Runnable() {
                    public void run() {    
                  	  startActivity(new Intent(Settings.ACTION_SETTINGS));
                    }    
                }); 
            }
    	  @JavascriptInterface
		public void anext() 
             {
        	  runOnUiThread(new Runnable(){
                  public void run()
                  	{
                	  if (!web_call.chkConnectionStatus())
    		              {
	    	                	  wv.loadUrl("javascript:showtxt(\""+CBOLbibleActivity.str_nonet+"<a href=%22javascript:window.web_call.set_network();%22>"
			    							+CBOLbibleActivity.str_enablenet+"</a>\");");                   		
	    				            return;	
    				      }
                	  chap_next.performClick();
                  	}
                   });
             } 
    	  @JavascriptInterface
		public void goplay()
          	{
        	  runOnUiThread(new Runnable(){ 
                  public void run() 
                  	{
                	  if (!web_call.chkConnectionStatus())
	    		          {
		    	                	  wv.loadUrl("javascript:showtxt(\""+CBOLbibleActivity.str_nonet+"<a href=%22javascript:window.web_call.set_network();%22>"
				    							+CBOLbibleActivity.str_enablenet+"</a>\");");                   		
		    				 return;	
	    				 }
                 	 proc_audio();
                  	}
                 });   
             }
    	  @JavascriptInterface
		public void noplay(int v) {in_audio=-1;};
		@JavascriptInterface
		public String play(int v) {

        	     if (!web_call.chkConnectionStatus())
	              {                		
				            return  CBOLbibleActivity.str_nonet+"<a href=\"javascript:window.web_call.set_network();\">"
	    							+CBOLbibleActivity.str_enablenet+"</a>";
			      }
        	        String msg;
        	        DecimalFormat df = new DecimalFormat("000");//設定格式
					String apre;
					if (av[v].equals("tcv")) apre="C";
					else apre="";
        	        String aurl="\"https://media.fhl.net/"+av[v]+"/"+(book_pt+1)+apre
        	        		+"/"+(book_pt+1)+"_"+df.format(chap)+".mp3\"";
        	        String burl="\"https://media.fhl.net/"+av[v]+"/"+(book_pt+1)+apre
        	        		+"/"+(book_pt+1)+"_"+df.format(chap)+".ogg\"";
        	        msg=cav[v]+msg_audiobible+booklist[book_pt]+" "+chap+msg_chap+"<br/>"+
        	        		"<audio id=\"ab\" controls=\"controls\" preload><source src="+aurl+" type=\"audio/mpeg\"><source src="+burl+" type=\"audio/ogg\"></audio>";
        	        in_audio=v;
            	return msg;
             }
		@JavascriptInterface
		public void wmemo() {
      
            	 mHandler.post(new Runnable() {    
                     public void run() {    
                    	 	memo = inflater.inflate(R.layout.memo, null, false);
                   	    pmemo mm=new pmemo(CBOLbibleActivity.this,memo);
                     }    
                 }); 
             }
          
		@JavascriptInterface
		public String ver()
          {
        	String msg;
        	 if (version1>=0 && bible_data[version1].downloaded==1)
        	 {
        		 msg="<input type=\"radio\" name=\"ver\" value=\"1\" checked=\"checked\">"+bible_data[version1].cname;
        		 if (version2>=0 && bible_data[version2].downloaded==1)
        			 msg=msg+"<input type=\"radio\" name=\"ver\" value=\"2\">"+bible_data[version2].cname;
        		 else
        			 msg=msg+"<input type=\"hidden\" name=\"rver\" value=\"1\">";
        	 }
        	 else if (version2>=0 && bible_data[version2].downloaded==1)
        		 msg="<input type=\"radio\" name=\"ver\" value=\"2\" checked=\"checked\">"+bible_data[version2].cname;
        	 else
        		 msg=bible_data[0].cname+":"; 
        	 ptmm=msg;
        	 return msg;
          }
		@JavascriptInterface
		public void search(String msg,String pars) {

             pd = ProgressDialog.show(CBOLbibleActivity.this, "Searching", "Searching...",true,true);
            // aaa=pars;
             String mpar[]=pars.split("_");
          	 sntmp=msg;
          	 RG=Integer.parseInt(mpar[1]);
          	 bid=Integer.parseInt(mpar[2]);
          	 eid=Integer.parseInt(mpar[3]); 
          	 sorg=Integer.parseInt(mpar[0]);
          	 vid=Integer.parseInt(mpar[4]);
          	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
      	   String str=settings.getString("history", "");
      	   mhist.add(0,"-3_"+sntmp+"_"+RG+"_"+bid+"_"+eid+"_"+sorg+"_"+vid);
   	       mhist.setSize(50);
      	   if (sntmp.length()>0)
      	   	    {
	      	    if (str.length()==0)
	      	    		settings.edit()
	      	    		.putString("history", "-3_"+sntmp+"_"+RG+"_"+bid+"_"+eid+"_"+sorg+"_"+vid)
	      	    		.apply();
	      	    else
	      	         {
	      	    	String []tmp=str.split(",");
	      	    	str=tmp[0];
	      	    	for(int i=1;i<tmp.length;i++)
	      	    	    {
	      	    		if (i>=20) break;
	      	    		str=str+","+tmp[i]; 
	      	    	    }
	      	    	str=str.replaceAll("-3_"+sntmp+"_"+RG+"_"+bid+"_"+eid+"_"+sorg+"_"+vid+",","");
	       		str=str.replaceAll("-3_"+sntmp+"_"+RG+"_"+bid+"_"+eid+"_"+sorg+"_"+vid,"");
	      	    	settings.edit()
	      	    	.putString("history", "-3_"+sntmp+"_"+RG+"_"+bid+"_"+eid+"_"+sorg+"_"+vid+","+str)
	      	    	.apply();
	      	      }
      	   	    }
          	 sHandler.post(new Runnable() {    
                   public void run() {  
                     wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
                	   wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.search(sntmp,sorg,RG,bid,eid,vid))+"\")");
                	   pd.dismiss();
                
                   }    
               });
           }
		@JavascriptInterface
		public void wquery() 
          {
        	if (in_search)
        	{
        		runOnUiThread(new Runnable(){
                    public void run()
                    	{
                  	  bot_search.setText(msg_go_text);  
                    	}
                });
        		return;
        	}
        	
        	  query_db();
        	  mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
      	      mhist.setSize(50);
        	  //wv.scrollTo(0, 0); 
        	  in_search=false;
        	  runOnUiThread(new Runnable(){
                  public void run()
                  	{
                	  //rbible();
                	  bot_search.setText(msg_go_search);  
                  	}
              });
          }
		@JavascriptInterface
		public void squery(int ibook_pt,int ichap) 
          {
        	 book_pt=ibook_pt;
        	 chap=ichap;
        	 sec=1;
      	in_search=false;
      	 runOnUiThread(new Runnable(){
             public void run()
             	{
            	 wv.loadUrl("file:///android_asset/wv.html");
           	    bot_search.setText(msg_go_search);  
             	}
            });   
      	   mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
	      mhist.setSize(50);
      	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
      	 settings.edit()
			.putString("book_pt", ""+book_pt)
			.apply();
   	   settings.edit()
 			.putString("chap", ""+chap)
 			.apply();
          }
		@JavascriptInterface
		public void squery(int ibook_pt,int ichap,int isec) 
        {
      	 book_pt=ibook_pt;
      	 chap=ichap;
      	 sec=isec;
    	    in_search=false;
    	    runOnUiThread(new Runnable(){
           public void run()
           	  {
              wv.loadUrl("file:///android_asset/wv.html");
         	  bot_search.setText(msg_go_search);  
           	 }
            });   
    		mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
  	      mhist.setSize(50);
    	  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
    	   settings.edit()
			.putString("book_pt", ""+book_pt)
			.apply();
 	       settings.edit()
			.putString("chap", ""+chap)
			.apply();
 	      settings.edit()
			.putString("sec", ""+sec)
			.apply();
        }
		@JavascriptInterface
		public void par(String msg,int ichap,int isec,int mode) 
          {
          	 sntmp=msg;
          	 chap=ichap;
          	 sec=isec;
          	 pmode=mode;
          	 pchap=-1;psec=-1;nsec=-1;nchap=-1;
          	 int cnt=0;
          	mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
    	      mhist.setSize(50);
          	runOnUiThread(new Runnable(){
                public void run()
                	{
                	setContentView(comment);
                	if (!comment_view_load||wv_c==null)
                		findViews3();
                	pd = ProgressDialog.show(CBOLbibleActivity.this, "Load", msg_gosetup,true,true);
                	}
                 });
             for (int id=0;id<66;id++)
             	{
           	  if (bible_tool.ENGS[id].equals(msg))
		           	  	{
		           		  if (id<39) NTOT=2;
		           		  else  NTOT=1;
		           		  book_pt=id;
		           		  break;
		           	  	}
             	}
            if (!((pmode==0 && parsing_local)||(pmode==1 && comment_local)))
            	gurl=new get_url();

		    	 new Thread()
		    	   {
		             public void run() 
		             	{    
                    	 runOnUiThread(new Runnable(){
                             public void run()
                             	{
             		          	 if (pmode==0)
             		      	   		set_pmode.setText(msg_comm);
             		      	   else
             		      		   	set_pmode.setText(msg_orig);
                             	}
                         });
                  try {
                	  if (!((pmode==0 && parsing_local)||(pmode==1 && comment_local)))
                	  	  {
                		  if (!web_call.chkConnectionStatus())
   					           {
   						      mHandler.post(new Runnable() {    
   			                   public void run() {    
   			                    	  startActivity(new Intent(Settings.ACTION_SETTINGS));
   			                       }    
   			                       }); 
   					           }
			            	URL url = null;
	 	    			      URLConnection urlConnection;
	 	    			      String data=null;
	 	    			     String burl;
	 	    			     if (pmode==1)
	 			     		   burl=("https://bible.fhl.net/json/sc.php?gb="+gbcode+"&book=3&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
	 		          	  else
	 		          		  if (NTOT==1)
	 		          			  burl=("https://bible.fhl.net/json/qp.php?g=0&gb="+gbcode+"&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
	 		          		  else
	 		          			  burl=("https://bible.fhl.net/json/qp.php?g=5&gb="+gbcode+"&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
	 	    			    String content;
		    			     url  = new URL(burl);   
		    			     urlConnection = url.openConnection();
		    		         urlConnection.setAllowUserInteraction(false);
		    		         BufferedReader br = new BufferedReader(
		    		                                    new InputStreamReader(
		    		                                    urlConnection.getInputStream(),"utf-8"));
		    		           data="";
		    		         while ((content=br.readLine())!= null)
		    		        	   data=data+content+"\n";
		    		         br.close();
		    		         get_url.data=data;
                	  	  }
		        	       smode=2;
		               	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
		               	settings.edit()
		               	.putString("sec", ""+sec)
		               	.apply();
		               	settings.edit()
          				   .putString("chap", ""+chap)
          				   .apply();
		               	settings.edit()
		               	.putString("smode", ""+smode)
		               	.apply();
		               	settings.edit()
		               	.putString("pmode", ""+pmode)
		               	.apply();
		               	runOnUiThread(new Runnable(){
		                    public void run()
		                    	{
		                    	wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
			                    wv_c.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.par(sntmp,chap,sec,pmode))+"\")");
                                wv_c.loadUrl("javascript:setover();");
			                      if (pd!=null&&pd.isShowing())
			              	     		pd.dismiss();
		                    	}
		                     });
	             			 
                    	 } catch (Exception e) {
 	    			    	get_url.data="Error in get_url+"+e.toString();
 	    			    } 
		             	}
		    	   }.start();
 	    			   

          	 }
      }, "web_call");
      wv.loadUrl("file:///android_asset/wv.html");

      wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
		bible_view_load=true;
    }
	String ft="<html><head><style type=\"text/css\">table { border: 1px solid #00;\n		border-collapse: collapse;\n}	tr, td { border: 1px solid #000;	}</style></head><body>";
	 Thread worker;
    void pupdate()
   {
	   worker = new Thread(new Runnable(){

        private void updateUI(final List<Object> list)
        {
            if(worker.isInterrupted()){
                return;
            }
            runOnUiThread(new Runnable(){

                public void run()
                	{
                    // Update view and remove loading spinner etc...
                	}
            });
        }
        private List<Object> download()
         {
            return new ArrayList<Object>();
         }

		public void run() {
			updateUI(download());
			
			
		}});
       worker.start(); 

	}

    private void findViews3()
    {

      wv_c = (WebView) findViewById(R.id.comm_v);
      ask_sel=(Button)findViewById(R.id.go_sel);
  		sec_prev=(Button)findViewById(R.id.prev_sec);
  		sec_next=(Button)findViewById(R.id.next_sec);
  		go_text=(Button)findViewById(R.id.go_text);
  		set_pmode=(Button)findViewById(R.id.set_pmode);
  		bot_search=(Button)findViewById(R.id.bot_search);
  		go_hist=(Button)findViewById(R.id.go_hist);
  		//bot_setup=(Button)findViewById(R.id.call_setup);
  		buttonbarc=(LinearLayout)findViewById(R.id.buttonbarc);
    	buttonbarc.setVisibility(View.VISIBLE);
    	buttonbarc.clearFocus();
     	wv_c.getSettings().setJavaScriptEnabled(true); 
 		wv_c.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
     	wv_c.getSettings().setSupportZoom(true);
     	wv_c.getSettings().setBuiltInZoomControls(true);
     	wv_c.setWebChromeClient(new WebChromeClient());
     	wv_c.getSettings().setDomStorageEnabled(true);
      wv_c.setBackgroundColor(web_bcolor);   
     	// wv_c.loadUrl("file:///android_asset/wv_c.html");
     		wv_c.getSettings().setDefaultFontSize(Tsize);
    	if (pmode==0)
    		set_pmode.setText(msg_comm);
    	else 
    		set_pmode.setText(msg_orig);
    	set_pmode.setOnClickListener(do_set_pmode);
    	ask_sel.setOnClickListener(do_go_sel);
      sec_prev.setOnClickListener(do_sec_prev);
      sec_next.setOnClickListener(do_sec_next);
      go_text.setOnClickListener(do_go_text);
      bot_search.setOnClickListener(do_search);
      go_hist.setOnClickListener(do_go_hist);
      //bot_setup.setOnClickListener(do_setup);
      if (sproc==null)
    	  sproc=new web_call(wv_c,rdic,db);
      setZoomControlGone(wv_c);
      /***********************/
      wv_c.requestFocus(View.FOCUS_DOWN);
      wv_c.setOnTouchListener(new View.OnTouchListener()
      {
          public boolean onTouch(View v, MotionEvent event)
          {
              switch (event.getAction())
               {
                  case MotionEvent.ACTION_DOWN:
                  case MotionEvent.ACTION_UP:
                      if (!v.hasFocus())
                      {
                          v.requestFocus();
                      }
                      break;
               }
              return false;
          }
      });
 /****************************/
      wv_c.addJavascriptInterface(new Object() {
    	  @JavascriptInterface
		public void sn(String msg,int npt) {
         	 sntmp=msg;
         	 snid=npt;
			  get_url.data =null;
         	 mHandler.post(new Runnable() {    
                  public void run() {  
                	  sndic = inflater.inflate(R.layout.sndic, null, false);
                	  /******
					  gurl=new get_url();
					  new Thread() {
						  public void run() {
							  URL url = null;
							  URLConnection urlConnection;
							  String data = null;
							  String burl="";
							  if (NTOT == 1) {
								  burl = ("https://bible.fhl.net/json/sbdag.php?gb=" + gbcode + "&k=" + sntmp);
								  String content;
								  try {
									  url = new URL(burl);
									  urlConnection = url.openConnection();
									  urlConnection.setAllowUserInteraction(false);
									  BufferedReader br = new BufferedReader(
											  new InputStreamReader(
													  urlConnection.getInputStream(), "utf-8"));
									  data = "";
									  while ((content = br.readLine()) != null)
										  data = data + content + "\n";
									  br.close();
								  } catch (Exception e) {
									  data = "Error in get_urlzz===" + e.toString() + burl;
								  }
								  get_url.data = data;
							  }
							  else get_url.data ="";
						  }
					  }.start();

					  int cnt=0;
					  try {
						  while (get_url.data == null && cnt<=500) {
							  Thread.sleep(100);
							  cnt=cnt+100;
						  }
					  }
					  catch(Exception e){};
					   ****/
                	  psndic snDialog = new psndic(CBOLbibleActivity.this,sndic,""+sntmp,snid,sproc.sn(sntmp,snid));
       	        	 // snDialog.show();
                  }    
              }); 
          }
    	  @JavascriptInterface
	public void wquery()
          {
    	   runOnUiThread(new Runnable(){
               public void run()
               	{
            	   //wv_c.loadUrl("javascript:showtxt(\""+ENGS[book_pt]+"  "+Pchap+"  "+sec+"  "+pmode+"\")");
            	   wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
                   wv_c.loadUrl("javascript:setover();");
               	}
    	   });
          }
    	  @JavascriptInterface
		public void set_network() {

          	 mHandler.post(new Runnable() {    
                   public void run() {    
                 	  startActivity(new Intent(Settings.ACTION_SETTINGS));
                   }    
               }); 
           }
    	  @JavascriptInterface
		public void wmemo() {
              
         	 mHandler.post(new Runnable() {    
                  public void run() {    
                 	 	memo = inflater.inflate(R.layout.memo, null, false);
                	    pmemo mm=new pmemo(CBOLbibleActivity.this,memo);
                  }    
              }); 
          }
    	  @JavascriptInterface
		public void ref(String data,int pt) {
        		sntmp=data;
        		book_pt=pt;
        		mhist.add(0,"-4_"+book_pt+"_"+sntmp);
      	      mhist.setSize(50);
           	 pHandler.post(new Runnable() {    
                    public void run() {    
                    	setContentView(bible);
                    	if (bible_view_load==false||wv==null)
                    		findViews2();
                    	smode=1;
                    	runOnUiThread(new Runnable(){
       	                 public void run()
       	                     	{
                        	 wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(bible_tool.proc_ref(sntmp,book_pt))+"\")"); 
       	                	 wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
       	                     	}
                   	     });
                  	  
                    }    
                }); 
            }
    	  @JavascriptInterface
		public void par(String msg,int ichap,int isec,int mode) 
          {
          	 sntmp=msg;
          	 chap=ichap;
          	 sec=isec;
          	 pmode=mode;
          	mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
    	      mhist.setSize(50);
          	pchap=-1;psec=-1;nsec=-1;nchap=-1;
          	int cnt=0,test=0;
          	runOnUiThread(new Runnable(){
                public void run()
                	{
                	setContentView(comment);
                	pd = ProgressDialog.show(CBOLbibleActivity.this, "Load", msg_gosetup,true,true);
                	}
            });
          	
            for (int id=0;id<66;id++)
            	{
          	  if (bible_tool.ENGS[id].equals(msg))
		           	  	{
		           		  if (id<39) NTOT=2;
		           		  else  NTOT=1;
		           		  book_pt=id;
		           		  break;
		           	  	}
            	}
            runOnUiThread(new Runnable(){
                public void run()
                	{
		          	 if (pmode==0)
		      	   		set_pmode.setText(msg_comm);
		      	   else
		      		   	set_pmode.setText(msg_orig);
                	}
            });
            if (!((pmode==0 && parsing_local)||(pmode==1 && comment_local)))
		          	gurl=new get_url();
            new Thread()
	    	   {  
                   public void run() 
                   		{  
                	   if (!((pmode==0 && parsing_local)||(pmode==1 && comment_local)))
                	       {
                		   if (!web_call.chkConnectionStatus())
					           { 
						      mHandler.post(new Runnable() {    
			                   public void run() {    
			                    	  startActivity(new Intent(Settings.ACTION_SETTINGS));
			                       }    
			                       }); 
					           }
	                	   URL url = null;
		    			      URLConnection urlConnection;
		    			      String data=null;
		    			      String burl;
		    			     if (pmode==1)
				     		       burl=("https://bible.fhl.net/json/sc.php?gb="+gbcode+"&book=3&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
			          	  else
			          		  if (NTOT==1)
			          			  burl=("https://bible.fhl.net/json/qp.php?g=0&gb="+gbcode+"&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
			          		  else
			          			  burl=("https://bible.fhl.net/json/qp.php?g=5&gb="+gbcode+"&engs="+sntmp.replaceAll(" ","+")+"&chap="+chap+"&sec="+sec);
		    			    String content;
		    			    try { 
			    			     url  = new URL(burl);   
			    			     urlConnection = url.openConnection(); 
			    		         urlConnection.setAllowUserInteraction(false);
			    		         BufferedReader br = new BufferedReader(
			    		                                    new InputStreamReader(
			    		                                    urlConnection.getInputStream(),"utf-8"));
			    		           data="";
			    		         while ((content=br.readLine())!= null)
			    		        	   data=data+content+"\n";
			    		         br.close();
		    			    } catch (Exception e) {
		    			    		data="Error in get_url==="+e.toString()+burl;
		    			     } 
		    			     get_url.data=data;
                	       }
                	     smode=2;
                       	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
                       	settings.edit()
                       	.putString("sec", ""+sec)
                       	.apply();
		               	settings.edit()
          				   .putString("chap", ""+chap)
          				   .apply();
                       	settings.edit()
                       	.putString("smode", ""+smode)
                       	.apply();
                       	settings.edit()
                       	.putString("pmode", ""+pmode)
                       	.apply();
                	     runOnUiThread(new Runnable(){
                             public void run()
                             	{
                             wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
                             String stmp=sproc.par(sntmp,chap,sec,pmode);
                             wv_c.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(stmp)+"\")");
                             wv_c.loadUrl("javascript:setover();");
                               if (pd.isShowing())
                            	   pd.dismiss();
                             	}
                             });
                       
                   		}
                   }.start();
          	 }
      }, "web_call");
      wv_c.loadUrl("file:///android_asset/wv_c.html");
      /***********/
      try {
          Thread.sleep(300);//delay for load wv_c.html
      } catch (InterruptedException e) {
          e.printStackTrace();
           }
      /************/
      wv_c.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
      comment_view_load=true;
    }
    StatFs statFs;
    private void init_db()
    {
         String DB_PATH = getApplicationInfo().dataDir + "/databases/";
 		 String DB_NAME = getString(R.string.db_name);
 		 String DB_SOURCE = getString(R.string.db_source);
         String NCV_SOURCE = getString(R.string.ncv_source);
         String NCV_NAME = getString(R.string.ncv_name);
         String BIBLE_NCV_File="";
 		 String SD_PATH=getString(R.string.sdpath);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
			SD_PATH=SD_PATH+"A";
		}
 		 DB_PRE=getString(R.string.db_pre);
 		 gbcode=Integer.parseInt(getString(R.string.GBCODE));
 		 File SDCardpath = Environment.getExternalStorageDirectory();
         File myDataPath = new File( SDCardpath.getAbsolutePath() + SD_PATH );
         if( !myDataPath.exists() ) myDataPath.mkdirs();
         //check if not SDcard or not writable (Scoped Storage), use app internal path
         if (!myDataPath.exists() || !myDataPath.canWrite()) 
            {
        	    if ((new File(DB_PATH + DB_NAME)).exists() == false) 
        	     {
        	    	File f = new File(DB_PATH);
        	    	if (!f.exists()) {
        	    		f.mkdirs();
        	    	}
        	     }
        	 	BIBLE_DB_File=DB_PATH+DB_NAME;
                BIBLE_NCV_File=DB_PATH+NCV_NAME;
        	 	LOCAL_DIR=DB_PATH;
        	 	statFs = new StatFs(Environment.getRootDirectory().getAbsolutePath()); 
            }
         else
         	{
        	 	BIBLE_DB_File=SDCardpath.getAbsolutePath() + SD_PATH+"/"+DB_NAME;
                BIBLE_NCV_File=SDCardpath.getAbsolutePath() + SD_PATH+"/"+NCV_NAME;
        	 	LOCAL_DIR=SDCardpath.getAbsolutePath() + SD_PATH+"/";
        	 	statFs = new StatFs(Environment.getExternalStorageDirectory().getAbsolutePath()); 
         	}
         try //check database and copy it 
           {
        	 if  ((new File(BIBLE_DB_File)).exists() == false)
        	 {
        		 InputStream fis = getBaseContext().getAssets().open(DB_SOURCE);
        		 ZipInputStream zin = new  ZipInputStream(new BufferedInputStream(fis));
        		 int BUFFER = 4096;
        		 int count;
        		 byte[] buffer = new byte[4096];
        		 OutputStream fos = new FileOutputStream(BIBLE_DB_File);
        		 BufferedOutputStream dest = new  BufferedOutputStream(fos, BUFFER);
        		 while(( zin.getNextEntry()) != null) {
        			 while ((count = zin.read(buffer, 0, BUFFER)) != -1) {
        				   //System.out.write(x);
        				   dest.write(buffer, 0, count);
        				}
        			 dest.flush();
        			 dest.close();
        		 }
        		 zin.close();
				 SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
					 settings.edit()
			       	.putString("unv_ver", dbversion)
			       	.apply();
        		 AlertDialog aboutDialog = gaboutDialog(msg_about_us,"");
   	        	aboutDialog.show();
        	 }
        	 /********
             if  ((new File(BIBLE_NCV_File)).exists() == false)
               {
                   InputStream fis = getBaseContext().getAssets().open(NCV_SOURCE);
                   ZipInputStream zin = new  ZipInputStream(new BufferedInputStream(fis));
                   int BUFFER = 4096;
                   int count;
                   byte[] buffer = new byte[4096];
                   OutputStream fos = new FileOutputStream(BIBLE_NCV_File);
                   BufferedOutputStream dest = new  BufferedOutputStream(fos, BUFFER);
                   while(( zin.getNextEntry()) != null) {
                       while ((count = zin.read(buffer, 0, BUFFER)) != -1) {
                           //System.out.write(x);
                           dest.write(buffer, 0, count);
                       }
                       dest.flush();
                       dest.close();
                   }
                   zin.close();
                   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
                   settings.edit()
                           .putString("unv_ver", dbversion)
                           .apply();
               }
			  *******/
			} catch (Exception e) {
				e.printStackTrace();
			}

         String nfile;
         	nfile=LOCAL_DIR+DB_PRE+"parsing.db";
         if ((new File(nfile)).exists())
         	{
        	 if (db_parsing==null || !db_parsing.isOpen())
        	 	db_parsing=SQLiteDatabase.openOrCreateDatabase(nfile, null);
        	 	parsing_local=true;
         	}
         else parsing_local=false;
         nfile=LOCAL_DIR+DB_PRE+"comment.db";
         if ((new File(nfile)).exists())
         	{
        	 if (db_comment==null||!db_comment.isOpen())
        	 	db_comment=SQLiteDatabase.openOrCreateDatabase(nfile, null);
        	 	comment_local=true;
         	}
         else comment_local=false;
         if (db==null||!db.isOpen()) {
			 db = SQLiteDatabase.openOrCreateDatabase(BIBLE_DB_File, null);
		 }
         //check valid bible
         SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
        if (System.currentTimeMillis()-checktime>7*86400000||settings.getString("valid_book", "").length()<=0)
           {	
		         int cnt=0;
		        	 gurl=new get_url();
		  		    gurl.execute("https://bible.fhl.net/json/abv.php");
				    pupdate();
				    try
			     	 {
			    	 	while (get_url.isDownload==false)
			    	 	{
			    		 Thread.sleep(100);
			    		 cnt++;
			    		 if (cnt>10)
			    			 break;
			    	 	}
			     	 }
			     	catch(Exception ee){} 
			    if (get_url.data!=null && get_url.data.length()>0 )
			    {
			    	bible_data=bible_tool.get_valid_book(get_url.data);
			    	if (bible_data!=null && bible_data.length>0)
			    	{
				    	String valids;
				    	if (bible_data[0]!=null)
				    		valids=bible_data[0].book+"_"+bible_data[0].cname+"_"+bible_data[0].proc
			    				+"_"+bible_data[0].strong+"_"+bible_data[0].ntonly+"_"+bible_data[0].otonly
			    				+"_"+bible_data[0].downloaded+"_"+bible_data[0].nversion+"_"+bible_data[0].can_download;
				    	else
				    		valids="";
				    	for(int i=1;i<bible_data.length;i++)
				    	{
				    		if (bible_data[i]==null) continue;
				    		valids=valids+","+bible_data[i].book+"_"+bible_data[i].cname+"_"+bible_data[i].proc
				    				+"_"+bible_data[i].strong+"_"+bible_data[i].ntonly+"_"+bible_data[i].otonly
				    				+"_"+bible_data[i].downloaded+"_"+bible_data[i].nversion+"_"+bible_data[i].can_download;
				    	}
		               	settings.edit()
		               	.putString("valid_book", ""+valids)
		               	.apply();
		               	settings.edit()
		               	.putString("comment_version", comment_version)
		               	.apply();
		               	settings.edit()
		               	.putString("parsing_version", parsing_version)
		               	.apply();
			    	}
			    }
           }
		    if (bible_data==null || bible_data.length>=0)
		    {
		    	String valids=settings.getString("valid_book", "");
		    	if (valids.length()>0)
		    	{
		    		String[] bstring=valids.split(",");
		    		String[] cstring;
		    		bible_data=new version_data[bstring.length];
		    		for (int i=0;i<bstring.length;i++)
		    		{
		    			cstring=bstring[i].split("_");
		    			if (cstring.length!=8 && cstring.length!=9)
		    				continue;
		    			bible_data[i]=new version_data();
		    			bible_data[i].book=cstring[0].trim();
		    			bible_data[i].cname=cstring[1].trim();
		    			bible_data[i].proc=Integer.parseInt(cstring[2].trim());
		    			bible_data[i].strong=Integer.parseInt(cstring[3].trim());
		    			bible_data[i].ntonly=Integer.parseInt(cstring[4].trim());
		    			bible_data[i].otonly=Integer.parseInt(cstring[5].trim());
		    			bible_data[i].nversion=cstring[7].trim();
						if (cstring.length==9)
							bible_data[i].can_download=Boolean.parseBoolean(cstring[8].trim());
						else bible_data[i].can_download=true;
		    			if (bible_data[i].book.equals("web")||bible_data[i].book.equals("unv")||bible_data[i].book.equals("lcc")
		    					||bible_data[i].book.equals("tibet")||bible_data[i].book.equals("wlunv")||bible_data[i].book.equals("bbe")
								||bible_data[i].book.equals("asv")||bible_data[i].book.equals("darby")||bible_data[i].book.equals("erv")
								||bible_data[i].book.equals("bhs")||bible_data[i].book.equals("fhlwh")||bible_data[i].book.equals("lxx")
								||bible_data[i].book.equals("russia`n")||bible_data[i].book.equals("korean")||bible_data[i].book.equals("jp")
								||bible_data[i].book.equals("sgebklcl")||bible_data[i].book.equals("sgebklhl")||bible_data[i].book.equals("vietnamese")
								||bible_data[i].book.equals("bklcl")||bible_data[i].book.equals("bklhl")||bible_data[i].book.equals("prebklcl")
		    					||bible_data[i].book.equals("nt1864")||bible_data[i].book.equals("cbol")||bible_data[i].book.equals("kjv"))
		    				bible_data[i].can_download=true;
		    			else
		    				bible_data[i].can_download=false;
		    			nfile=LOCAL_DIR+"bible_"+DB_PRE+bible_data[i].book+".db";
		    			if (bible_data[i].book.equals("unv")) {
							bible_data[i].downloaded = 1;
							bible_data[i].lversion = settings.getString(bible_data[i].book + "_ver", "");
						}
		    			/******
		    			else if (bible_data[i].book.equals("ncv"))//add ncv
		    			{
		    				bible_data[i].downloaded=1;
		    				bible_data[i].lversion="";
		    			}
						 *******/
		    			else if ((new File(nfile)).exists())
			         	{
			        	 	bible_data[i].downloaded=1;
			        	 	bible_data[i].lversion=settings.getString(bible_data[i].book+"_ver", "");
							if (!bible_data[i].can_download) {
								(new File(nfile)).delete();
								bible_data[i].downloaded=0;
							}
			         	}
			         else 
			         	{
			        	   bible_data[i].downloaded=0;
			        	   bible_data[i].lversion="";
			         	}
		    		}
		    		
		    	}
		    	else
		    	{
		    		bible_data=new version_data[1];
		    		bible_data[0]=new version_data();
		    		bible_data[0].book="unv";
		    		bible_data[0].cname="UNV";
		    		bible_data[0].proc=0;
		    		bible_data[0].strong=1;
		    		bible_data[0].ntonly=0;
		    		bible_data[0].otonly=0;	
		    		bible_data[0].downloaded=1;
		    		bible_data[0].can_download=false;
		    		bible_data[0].nversion="";
		    		bible_data[0].lversion="";
		    	}
		    }// if (bible_data==null || bible_data.length>=0)
    }
    static verse net1_verse[]=null;
    static verse net2_verse[]=null;
    static Cursor cursor ;
	public String to_utf(String input){
		StringBuilder b = new StringBuilder();
		for (char c : input.toCharArray())
			b.append("\\u").append(String.format("%04X", (int) c));
		return b.toString();
	}
    public void query_db()
    {
    	
    	   new Thread()
    	   {
             public void run() 
             	{    
            	 
            	 if (chap==0) chap=1;
            	 if ((version1>=0 &&version1<bible_data.length && bible_data[version1].downloaded==0) || (version2>=0 &&version2<bible_data.length&& bible_data[version2].downloaded==0))
            	     {
	            	 runOnUiThread(new Runnable(){
	                 public void run()
	                     	{
	                     	pdq = ProgressDialog.show(CBOLbibleActivity.this, "Load....", msg_gosetup,true,true);
	                     	}
	                      });
            	     }
            	 else
            		 	pdq=null;
            	 if (show_flag)
            	 {
	            	 runOnUiThread(new Runnable(){
		                 public void run()
		                     	{
		                	 //wv.loadUrl("file:///android_asset/wv.html");  
		                	 wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
		                     	}
	            	     });
            	 }
            	 net1_verse=null;
            	 net2_verse=null;
		    	 if (version1>=0&&version1<bible_data.length)
		    	 {
		    		 
		    		 if (bible_data[version1].downloaded==1)
		    		 {
		    			 if (bible_data[version1].book.equals("unv"))
		    				 db1=db;
		    			 else if (db1==null||!db1.isOpen())
		    	        	 	db1=SQLiteDatabase.openOrCreateDatabase(LOCAL_DIR+"bible_"+DB_PRE+bible_data[version1].book+".db", null);
                         boolean enc=false;
                         if (bible_data[version1].book.equals("ncv"))
                             enc=true;
		    			 try {
		    				 if(cursor!=null && !cursor.isClosed()) cursor.close();
				         if (stronged==0 && bible_data[version1].strong==1)
				        	 	cursor = db1.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from nstr"+bible_data[version1].book+" as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" order by A.id asc", null);
				         else
				     	 		cursor = db1.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from "+bible_data[version1].book+" as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" order by A.id asc", null);
				         if (cursor.getCount() > 0) 
				            {
							   net1_verse=new verse[cursor.getCount()];
							   cursor.moveToFirst();
								for(int i=0; i<cursor.getCount(); i++) 
								{
									net1_verse[i]=new verse();
									net1_verse[i].chap=cursor.getInt(1);
									net1_verse[i].sec=cursor.getInt(2);
                                    if (enc)
                                        net1_verse[i].txt=new String(bible_tool.DecryptAES(ivb, kb, Base64.decode(cursor.getString(3).getBytes("UTF-8"), Base64.DEFAULT)));
                                    else
									    net1_verse[i].txt=cursor.getString(3);
									net1_verse[i].snid=cursor.getInt(4)-1;
									net1_verse[i].engs=ENGS[book_pt];
									if (net1_verse[i].txt.equals("a")||net1_verse[i].txt.equals("b")||net1_verse[i].txt.equals("c"))
										net1_verse[i].txt=msg_merge_last_sec;
									cursor.moveToNext();
								}		
						    }
				         cursor.close();
		    			 } catch (Exception e) {
		    				 if (cursor==null ||cursor.getCount()<=0)
		    					 net1_verse=null;
							}
						
		    		 }//downloaded
		    		 else
		    		 {
		    			 if (!web_call.chkConnectionStatus())
		    		      {
		    				 if (version2>=0 && bible_data[version2].downloaded==0)
		    				 {
		    					 if (show_flag)
		    					 {
		    						 runOnUiThread(new Runnable(){
			    	                 public void run()
			    	                     	{
			    	                	 if (pdq!=null && pdq.isShowing())
			    	                		 pdq.dismiss();
			    	                	  wv.loadUrl("javascript:showtxt(\""+CBOLbibleActivity.str_nonet+"<a href=%22javascript:window.web_call.set_network();%22>"
					    							+CBOLbibleActivity.str_enablenet+"</a>\");");
			    	                     	}
		    						 });
		    					 }
			    				
			    				 return;	
		    				 }
		    		      }
	    			    URL url = null;
	    			    URLConnection urlConnection;
	    			    String data=null;
	    			    String burl=null;
                         try {
                             if (stronged == 0 && bible_data[version1].strong == 1)
                                 burl = ("https://bible.fhl.net/json/qb.php?gb=" + gbcode + "&chineses=" + URLEncoder.encode(chineses[book_pt], "utf-8") + "&chap=" + chap + "&version=nstr" + bible_data[version1].book);
                             else
                                 burl = ("https://bible.fhl.net/json/qb.php?gb=" + gbcode + "&chineses=" + URLEncoder.encode(chineses[book_pt], "utf-8") + "&chap=" + chap + "&version=" + bible_data[version1].book);
                         }
                         catch(Exception ee){}
	    			    String content;
	    			    try {
		    			     url  = new URL(burl);   
		    			     urlConnection = url.openConnection();
		    		         urlConnection.setAllowUserInteraction(false);
		    		         BufferedReader br = new BufferedReader(
		    		                                    new InputStreamReader(
		    		                                    urlConnection.getInputStream(),"utf-8"));
		    		           data="";
		    		         while ((content=br.readLine())!= null)
		    		        	   data=data+content+"\n";
		    		         br.close();
	    			    } catch (Exception e) {
	    			    		data="Error in get_url-"+e.toString();
	    			    } 
			           if (data!=null &&  data.length()>0)
			        	   		net1_verse=bible_tool.parse_net_verse(data);
		    		 }	 
		            
		    	 }
		       if (version2>=0 && version2<bible_data.length)//query network
		         {
		    	   if (bible_data[version2].downloaded==1)
		    	    {
		    		    if (bible_data[version2].book.equals("unv"))
		    				 db2=db;
		    		    else if (db2==null||!db2.isOpen())
		    	        	 	db2=SQLiteDatabase.openOrCreateDatabase(LOCAL_DIR+"bible_"+DB_PRE+bible_data[version2].book+".db", null);
                        boolean enc=false;
                        if (bible_data[version2].book.equals("ncv"))
                            enc=true;
		    		   try {
		    			   if(cursor!=null && !cursor.isClosed()) cursor.close();
				         if (stronged==0 && bible_data[version2].strong==1)
				        	 	cursor = db2.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from nstr"+bible_data[version2].book+" as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" order by A.id asc", null);
				         else
				     	 		cursor = db2.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from "+bible_data[version2].book+" as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" order by A.id asc", null);
				         if (cursor.getCount() > 0) {
							   net2_verse=new verse[cursor.getCount()];
							   cursor.moveToFirst();
							
								for(int i=0; i<cursor.getCount(); i++) 
								{
									net2_verse[i]=new verse();
									net2_verse[i].chap=cursor.getInt(1);
									net2_verse[i].sec=cursor.getInt(2);
                                    if (enc)
                                       // net2_verse[i].txt=(Base64.decode(cursor.getString(3).getBytes("UTF-8"), Base64.DEFAULT)).length+"  ";
                                        net2_verse[i].txt=new String(bible_tool.DecryptAES(ivb, kb, Base64.decode(cursor.getString(3).getBytes("UTF-8"), Base64.DEFAULT)));
                                    else
									    net2_verse[i].txt=cursor.getString(3);
									net2_verse[i].snid=cursor.getInt(4)-1;
									net2_verse[i].engs=ENGS[book_pt];
									if (net2_verse[i].txt.equals("a")||net2_verse[i].txt.equals("b")||net2_verse[i].txt.equals("c"))
										net2_verse[i].txt=msg_merge_last_sec;
									cursor.moveToNext();
								}	
				         }
				         cursor.close();
		    		   } catch (Exception e) {
		    			   if (cursor==null ||cursor.getCount()<=0)
		    					 net2_verse=null;
						}
						
		  		  }//downloaded
		  		  else
		  		   {
		  			String data=null;
		  			   if (web_call.chkConnectionStatus())
				       {
		  				
		  				    URL url = null;
		    			    URLConnection urlConnection;
		    			    String burl=null;
                           try {
                               if (stronged == 0 && bible_data[version2].strong == 1)
                                   burl = ("https://bible.fhl.net/json/qb.php?gb=" + gbcode + "&chineses=" + URLEncoder.encode(chineses[book_pt], "utf-8") + "&chap=" + chap + "&version=nstr" + bible_data[version2].book);
                               else
                                   burl = ("https://bible.fhl.net/json/qb.php?gb=" + gbcode + "&chineses=" + URLEncoder.encode(chineses[book_pt], "utf-8") + "&chap=" + chap + "&version=" + bible_data[version2].book);
                           }
                           catch (Exception ee){}
		    			    String content;
		    			    try {
			    			     url  = new URL(burl);   
			    			     urlConnection = url.openConnection();
			    		         urlConnection.setAllowUserInteraction(false);
			    		         BufferedReader br = new BufferedReader(
			    		                                 new InputStreamReader(
			    		                                urlConnection.getInputStream(),"utf-8"));
			    		           data="";
			    		         while ((content=br.readLine())!= null)
			    		        	   data=data+content+"\n";
			    		         br.close();
		    			    } catch (Exception e) {
		    			    		data="Error in get_url3"+e.toString();
		    			    }
	    			    }//chkConnection
			           if (data!=null &&  data.length()>0)
			        	   		net2_verse=bible_tool.parse_net_verse(data);
		  		     }
		           }
		       String msg=booklist[book_pt]+"&nbsp;&nbsp;<a href=\"javascript:window.web_call.wmemo();\">"+msg_memo+"</a>";
		       msg=msg+"&nbsp;&nbsp;<a href=\"javascript:window.web_call.goplay();\">"+msg_audiobible+"</a>";
		       msg=msg+"<br/><table border=\"0\"><tr align=\"center\"><td>"+msg_chap+msg_sec+"</td>";
               if (net1_verse!=null)
                   msg=msg+"<td>"+bible_data[version1].cname+"</td>";
               if (net2_verse!=null)
                   msg=msg+"<td>"+bible_data[version2].cname+"</td>";
               msg=msg+"</tr>";
			   int Psec=sec;
			   if(show_flag)
				 {
					 int scount=0;
					 if (net1_verse==null &&net2_verse==null)
					 {
						 
							 runOnUiThread(new Runnable(){
					        public void run()
					           {
								  wv.loadUrl("javascript:showtxt(\""+msg_two_version_fail+" xx "+bible_tool.errmsg+"\");");
								  if (pdq!=null && pdq.isShowing())
									pdq.dismiss();
					            }
							 });
							return;
					 }
					 if (net1_verse==null)
						 scount=net2_verse.length;
					 else if (net2_verse==null)
						 scount=net1_verse.length;
					 else if (net1_verse.length>=net2_verse.length)
						 scount=net1_verse.length;
					 else scount=net2_verse.length;
					 int PPsec=Psec;
					 for (int i=0;i<scount;i++)
					 {
						if (net1_verse==null||i>=net1_verse.length||net1_verse[i]==null)
	                     {
	                     if (net2_verse==null||i>=net2_verse.length||net2_verse[i]==null)
	                             continue;
	                     chap=net2_verse[i].chap;
	                     sec=net2_verse[i].sec;
	                     }
	                else
	                     {
	                         chap=net1_verse[i].chap;
	                         sec=net1_verse[i].sec;
	                     }
						 if (sec==PPsec)
							 msg=msg+"<tr id=\"tag\"><td>"+chap+":"+sec+
								"<br/><nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",0);\">"+msg_orig+"</a></nobr> "
								+"<nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",1);\">"+msg_comm+"</a></nobr></td>";
						 else
							 msg=msg+"<tr><td>"+chap+":"+sec+
							"<br/><nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",0);\">"+msg_orig+"</a></nobr> "
							+"<nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",1);\">"+msg_comm+"</a></nobr></td>";
					    if (i==0) Psec=sec;
					    if (version1>=0 && net1_verse!=null && i<net1_verse.length 
					    		&& net1_verse[i]!=null &&net1_verse[i].txt!=null&&version1<bible_data.length)
					    {
					    	String tmp=net1_verse[i].txt;
					    	if (bible_data[version1].strong==1 && stronged==1)
					    		tmp=bible_tool.proc_Strong(tmp,net1_verse[i].snid);
					    	to_utf(tmp);
					    	if (bible_data[version1].proc==2) {
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                String []htmp=tmp.split("\n");
                                tmp="";
                                for(int hi=0;hi<htmp.length;hi++){
                                    //if (android.os.Build.VERSION.SDK_INT>=android.os.Build.VERSION_CODES.KITKAT)
                                        tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                    //else tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                }
                                msg = msg + "<td align=\"right\" class=\"g2\">" +tmp + "</td>";
                            }
					    	else if (bible_data[version1].proc==1) {
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n", "\n");
                                msg = msg + "<td class=\"g1\">" + tmp.replaceAll("\n", "<br/>").replaceAll("%", "%25") + "</td>";
                            }
					    	else if (bible_data[version1].proc==3)
					    	{
					    		String tmp_msg=""; 
					    		int ii,x;
                                char xx;
                                boolean ctl=false;
					    		for (ii=0;ii<tmp.length();ii++)
                                {
					    			xx=tmp.charAt(ii);
                                    x=xx;
                                    if (x=='<')
                                        ctl=true;
                                    else if (x=='>') {
                                        ctl=false;
                                        tmp_msg=tmp_msg+xx;
                                        continue;
                                    }
                                    if (ctl)
                                        tmp_msg=tmp_msg+xx;
                                    else
					    			    tmp_msg=tmp_msg+"&#"+x+";";
					    		}
					    		msg=msg+"<td class=\"g3\">"+tmp_msg+"</td>";  

					    	}
							else if (bible_data[version1].proc==4)
								msg=msg+"<td class=\"g4\">"+tmp+"</td>";
					    	else
					    		msg=msg+"<td>"+tmp+"</td>";
					    }
				       if (version2>=0 
				    		   &&net2_verse!=null
				    		   && i<net2_verse.length 
				    		   &&net2_verse[i]!=null
				    		   &&net2_verse[i].txt!=null
				    		   && version2<bible_data.length 
				    		   )
				        {
					    	String tmp=net2_verse[i].txt; 
					    	if (bible_data[version2].strong==1 && stronged==1)
					    		tmp=bible_tool.proc_Strong(tmp,net2_verse[i].snid);
							to_utf(tmp);
					    	if (bible_data[version2].proc==2) {
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                String []htmp=tmp.split("\n");
                                tmp="";
                                for(int hi=0;hi<htmp.length;hi++){
                                    //if (android.os.Build.VERSION.SDK_INT>=android.os.Build.VERSION_CODES.KITKAT)
                                        tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                   // else tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                }
                                msg = msg + "<td align=\"right\" class=\"g2\">" + tmp + "</td>";
                            }
                            else if (bible_data[version2].proc==1) {
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n", "\n");
                                msg = msg + "<td class=\"g1\">" + tmp.replaceAll("\n", "<br/>").replaceAll("%", "%25") + "</td>";
                            }
                            else if (bible_data[version2].proc==3)
					    	{
                                String tmp_msg="";
                                int ii,x;
                                char xx;
                                boolean ctl=false;
                                for (ii=0;ii<tmp.length();ii++)
                                {
                                    xx=tmp.charAt(ii);
                                    x=xx;
                                    if (x=='<')
                                        ctl=true;
                                    else if (x=='>') {
                                        ctl=false;
                                        tmp_msg=tmp_msg+xx;
                                        continue;
                                    }
                                    if (ctl)
                                        tmp_msg=tmp_msg+xx;
                                    else
                                        tmp_msg=tmp_msg+"&#"+x+";";
                                }
                                msg=msg+"<td class=\"g3\">"+tmp_msg+"</td>";
					    	}
							else if (bible_data[version2].proc==4)
								msg=msg+"<td class=\"g4\">"+tmp+"</td>";
					    	else
					    		msg=msg+"<td>"+tmp+"</td>";	
					     }
				       msg=msg+"</tr>"; 
				       sec=Psec;
					 }
					msg=msg+"</table>";
					sntmp=msg;
				    runOnUiThread(new Runnable(){
	                public void run()  
	                	{
	                	wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
	                	
    					   wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sntmp)+"\")");
	    					if (pdq!=null && pdq.isShowing()) 
	    						pdq.dismiss();
	                	}
	    				
	               });
				}
				else 
					show_flag=true;
				
             	}
    		}.start();
		  
    }
    private void rbible()//聖經閱讀、加入歷史
    {
    	setContentView(bible);
    	boolean pre_bible_view_load=bible_view_load;
 	   if (!bible_view_load||wv==null)
 		   findViews2();
 	   smode=1;
 	   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
 	   String str=settings.getString("history", "");
 	    if (str.length()==0)
 	    		settings.edit()
 	    		.putString("history", book_pt+"_"+chap)
 	    		.apply();
 	    else
 	     {
 	    	String []tmp=str.split(",");
 	    	str=tmp[0];
 	    	for(int i=1;i<tmp.length;i++)
 	    	{
 	    		if (i>=20) break;
 	    		str=str+","+tmp[i];
 	    	}
 	    	mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
    	   mhist.setSize(50);
 	    	str=str.replaceAll(book_pt+"_"+chap+",","");
  		   str=str.replaceAll(book_pt+"_"+chap,"");
 	    	settings.edit()
 	    	.putString("history", book_pt+"_"+chap+","+str)
 	    	.apply();
 	     }
 	   settings.edit()
		.putString("book_pt", ""+book_pt)
		.apply();
 	   settings.edit()
			.putString("chap", ""+chap)
			.apply();
 	   settings.edit()
			.putString("smode", ""+smode)
			.apply();
 	 if (pre_bible_view_load)
 	     query_db();
 	 wv.requestFocus();
 	  
    }
    private Button.OnClickListener do_go_text = new Button.OnClickListener()
         {
          public void onClick(View v)
             {
         	   setContentView(bible);
         	   if (bible_view_load==false || wv==null)
         		   findViews2();
         		   bible_view_load=true;
         	   smode=1;
         	   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
         	   settings.edit()
    				.putString("book_pt", ""+book_pt)
    				.apply();
         	   settings.edit()
       			.putString("chap", ""+chap)
       			.apply();
         	   settings.edit()
      			.putString("smode", ""+smode)
      			.apply();
         		   query_db();
         		  mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
           	   mhist.setSize(50);
         		  in_search=false;
         		  bot_search.setText(msg_go_search);   	    
             }
          };
          private Button.OnClickListener do_search = new Button.OnClickListener()
          {
           public void onClick(View v)
              {
          	  	
          	   setContentView(bible);
          	   if (bible_view_load==false||wv==null) 
          		   findViews2();
          	   if (in_search)
   	  			    {
          		   //query_db();
          		   rbible();
          		   in_search=false;
          		   bot_search.setText(msg_go_search);  
          		   return;
   	  			    }
          	   in_search=true;
          	   bot_search.setText(msg_go_text);
          	   wv.loadUrl("file:///android_asset/search.html");
          	   mhist.add(0,"1_-5");
      	      mhist.setSize(50);
          	   try{
          		   		Thread.sleep(300);
          	   		}
          	   		catch(Exception e){}
          	   wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
              }
           };
     private Button.OnClickListener do_go_sel = new Button.OnClickListener()
         {
          public void onClick(View v)
             {
        	  		seldialog();
             }
          };    
        private Button.OnClickListener do_go_comm = new Button.OnClickListener()
          {
           public void onClick(View v)
              {
          	   setContentView(comment);
          	   if (comment_view_load==false||wv_c==null)
          		   	findViews3();
          	   smode=2;
          	   if (v==go_comm)
          		   pmode=1;
          	   else pmode=0;
          	   wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
               wv_c.loadUrl("javascript:setover();");
          	 wv_c.requestFocus();
          	 mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
        	 mhist.setSize(50);
          	  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
          	  settings.edit()
   				.putString("smode", ""+smode)
   				.apply();

              }
           };  
        private Button.OnClickListener do_set_pmode = new Button.OnClickListener()
           {
            public void onClick(View v)
               {
            	
           	runOnUiThread(new Runnable(){
                public void run()
                	{
                	setContentView(comment);
                	   
                	   if (comment_view_load==false||wv_c==null)
                		   	findViews3();
		               if (pmode==1)
		           	   		{
		           		   	pmode=0;
		           	   		set_pmode.setText(msg_comm);
		           	   		}
		           	   else
		           	   		{
		           		   	pmode=1;
		           		   	set_pmode.setText(msg_orig);
		           	   		}
		             	wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
                        wv_c.loadUrl("javascript:setover();");
		             	mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
		           	 mhist.setSize(50);
		               wv_c.scrollTo(0,0);
                	}
            });
           	  SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
           	  settings.edit()
    				.putString("pmode", ""+pmode)
    				.apply();


               }
            };  
       private Button.OnClickListener do_sec_prev = new Button.OnClickListener()//前一節
          {
           public void onClick(View v)
              {
         	  
        	   int rid;
        	   setContentView(comment);
         	   if (comment_view_load==false||wv_c==null)
         		   	findViews3();
        	   if (pchap<0 || psec<0)
        	   {
        		   Cursor cursor;
        		   if (chap==0 && sec==0)
		 		       cursor = db.rawQuery("select A.id from nstrunv as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap=1 and A.sec=1", null);
        		   else    
		 		       cursor = db.rawQuery("select A.id from nstrunv as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" and A.sec="+sec, null);
		 		   if (cursor.getCount() > 0) 
		 		   {   
					   cursor.moveToFirst();
					    rid=cursor.getInt(0)-1;
					    if (rid==0) rid=0;
					    cursor.close();
					}
		 		  else  
		 		  {
		 			  rid=0;
		 			  cursor.close();
		 		  }
	    	 	  cursor = db.rawQuery("select main.id-1,A.chap,A.sec from nstrunv as A,main where A.engs=main.engs and A.id="+rid, null);
	    	 	  if (cursor.getCount() > 0) {  
	    	 		 cursor.moveToFirst();
	    	 		book_pt=cursor.getInt(0);
	    	 		if (chap!=cursor.getInt(1))
	 	  			{
	 	  				show_flag=false;
	 	  				chap=cursor.getInt(1);
    	 	  			sec=cursor.getInt(2);
	 	  				query_db();
	 	  			}
	    	 		 chap=cursor.getInt(1);
	    	 		 sec=cursor.getInt(2);
	    	 		cursor.close();
	    	 	 }
	    	 	 else
	    	 	 {
	    	 		 book_pt=0;
	    	 		 chap=1;
	    	 		 sec=1;
	    	 	 }
        	   }
        	   else
        	   {
	    	 		chap=pchap;sec=psec;
         	   	}
        	   pchap=-1;psec=-1;
        	 
        	   wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
               wv_c.loadUrl("javascript:setover();");
        	   //mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
          	   //mhist.setSize(50);
     	   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
     	   settings.edit()
			.putString("book_pt", ""+book_pt)
			.apply();
     	  settings.edit()
 			.putString("chap", ""+chap)
 			.apply();
     	   settings.edit()
  			.putString("sec", ""+sec)
  			.apply();
     	    wv_c.scrollTo(0,0);
              }
           }; 
        private Button.OnClickListener do_sec_next = new Button.OnClickListener()//下一節
           {
            public void onClick(View v)
               {
          	   int rid=0;
          	 setContentView(comment);
       	   if (comment_view_load==false||wv_c==null)
       		   	findViews3();
          	   if(nchap<0 || nsec<0)
          	   		{
          		   Cursor cursor = db.rawQuery("select A.id from nstrunv as A,main where A.engs=main.engs and A.engs = '"+ENGS[book_pt]+"' and A.chap="+chap+" and A.sec="+sec, null);
          		   if (cursor.getCount() > 0) {   
          			   cursor.moveToFirst();
          			   rid=cursor.getInt(0)+1;
          			   cursor.close();
    	    	 		
          		   		}
          		   else  
          				{
          			   rid=0;
          			   cursor.close();
          				}
          			
          		   cursor = db.rawQuery("select main.id-1,A.chap,A.sec from nstrunv as A,main where A.engs=main.engs and A.id="+rid, null);
	    	 	  		if (cursor.getCount() > 0) {  
	    	 	  			cursor.moveToFirst();
	    	 	  			book_pt=cursor.getInt(0);
	    	 	  			if (chap!=cursor.getInt(1))
	    	 	  			{
	    	 	  				show_flag=false;
	    	 	  				chap=cursor.getInt(1);
		    	 	  			sec=cursor.getInt(2);
	    	 	  				query_db();
	    	 	  			}
	    	 	  			chap=cursor.getInt(1);
	    	 	  			sec=cursor.getInt(2);
	    	 	  		}
	    	 	  		else
	    	 	  		{
	    	 	  			book_pt=0;
	    	 	  			chap=1;
	    	 	  			sec=1;
	    	 	  		}
	    	 	  		cursor.close();
          	   		}
          	   else
	          	   	{
		    	 		chap=nchap;sec=nsec;
	          	   	}
          	 nchap=-1;nsec=-1;
          	  //  cdic.setText(mm+"  "+rid+" "+Pchap+","+sec+","+pmode);
       	     wv_c.loadUrl("javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+","+pmode+")");
             wv_c.loadUrl("javascript:setover();");
         	   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
         	   settings.edit()
    			.putString("book_pt", ""+book_pt)
    			.apply();
         	  settings.edit()
     			.putString("chap", ""+chap)
     			.apply();
         	   settings.edit()
      			.putString("sec", ""+sec)
      			.apply();
         	  wv_c.scrollTo(0,0);
         	  //mhist.add(0,"2_"+book_pt+"_"+chap+"_"+sec+"_"+pmode);
      	     // mhist.setSize(50);
         	   //ENGS[book_pt]+"%' and unv.chap="+chap
               }
            };
      private Button.OnClickListener do_chap_prev = new Button.OnClickListener() //前一章
          {
           public void onClick(View v)
              {
        	   SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
        	   String str=settings.getString("history", "");
       	    if (str.length()>=0)	
       	     	{
       	    	String []tmp=str.split(",");
       	    	
       	    	if (tmp[0].equals(book_pt+"_"+chap))
       	    			str="";
       	    	else
       	    		str=tmp[0];
       	    	for(int i=1;i<tmp.length;i++)
       	    		{
       	    		if (i>=20) break;
       	    		if (str.length()>0)
       	    			str=str+","+tmp[i];
       	    		else 
       	    			str=tmp[i];
       	    		}
       	    	
       	     	}
        	   chap=chap-1;
        	   if (chap<=0)//previous book
        	   {
        		   book_pt=book_pt-1;
        		   if (book_pt<0)
        			   book_pt=65;
        		   chap=book_chap[book_pt];
        	   }
        	   query_db();
        	   mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
        	   mhist.setSize(50);
        	   in_search=false;
        	   bot_search.setText(msg_go_search);
        	   if (str.length()>0)
        	   {
        		   str=str.replaceAll(book_pt+"_"+chap+",","");
        		    str=str.replaceAll(book_pt+"_"+chap,"");
        		   settings.edit()
      	    	.putString("history", book_pt+"_"+chap+","+str)
      	    	.apply();
        	   }
        	   else
           		 settings.edit()
        	    	.putString("history", book_pt+"_"+chap)
        	    	.apply();
        	   settings.edit()
   			.putString("book_pt", ""+book_pt)
   			.apply();
        	   settings.edit()
      			.putString("chap", ""+chap)
      			.apply();
            	  sec=1;
            if (in_audio>=0)
          		       wv.loadUrl("javascript:dplay("+in_audio+")");
        	   wv.scrollTo(0,0);
        	   //ENGS[book_pt]+"%' and unv.chap="+chap
              }
           };     
        private Button.OnClickListener do_chap_next = new Button.OnClickListener() //後一章
           {
            public void onClick(View v)
               {
            	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
         	   String str=settings.getString("history", "");
        	    if (str.length()>=0)	
        	     {
        	    	String []tmp=str.split(",");
        	    	if (tmp[0].equals(book_pt+"_"+chap))
        	    			str="";
        	    	else
        	    		str=tmp[0];
        	    	for(int i=1;i<tmp.length;i++)
        	    	{
        	    		if (i>=20) break;
        	    		if (str.length()>0 )
        	    			str=str+","+tmp[i];
        	    		else
        	    			str=tmp[i];
        	    	}
        	    	
        	     }
            	chap=chap+1;
         	   if (chap>book_chap[book_pt])//previous book
         	   		{
         		   book_pt=book_pt+1;
         		   if (book_pt>65)
         			   book_pt=0;
         		   chap=1;
         	   		}
         	   query_db();
         	  mhist.add(0,"1_"+book_pt+"_"+chap+"_"+sec);
       	   mhist.setSize(50);
         	  in_search=false;
       	     bot_search.setText(msg_go_search);
         	  if (str.length()>0)
         	  	  {
         		    str=str.replaceAll(book_pt+"_"+chap+",","");
         		    str=str.replaceAll(book_pt+"_"+chap,"");
           	   settings.edit()
         	    	.putString("history", book_pt+"_"+chap+","+str)
         	    	.apply();
         	  	  }
         	  else
         		 settings.edit()
      	    	.putString("history", book_pt+"_"+chap)
      	    	.apply();
       	   settings.edit()
  				.putString("book_pt", ""+book_pt)
  				.apply();
       	   settings.edit()
     			.putString("chap", ""+chap)
     			.apply();
       	    sec=1;
       	   if (in_audio>=0)
       		       wv.loadUrl("javascript:dplay("+in_audio+")");
       	   wv.scrollTo(0,0);
               }
            };
        
         private Button.OnClickListener do_go_hist = new Button.OnClickListener()
            {
             public void onClick(View v)
                {
            	 SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
            	 String[] tmp,titem; 
            	 String str;
            	 setContentView(bible);
            	   if (bible_view_load==false||wv==null) 
            		   findViews2();
            	 str=settings.getString("history", "");
            	 if (str.length()==0)
            	 		  		return;
            	 tmp=str.split(",");
            	 history=new String[tmp.length+1];
            	 try
            	     {
	            	 for (int i=0;i<tmp.length;i++)
	            	     {
	            	    	 titem=tmp[i].split("_");
	            	    	 int bpt= Integer.parseInt(titem[0].trim());
	            	    	 if (bpt==-3)
	            	    	 	{
	            	    		 int nRG=Integer.parseInt(titem[2].trim());
	            	    		 if (nRG==0)
	            	    			 history[i]="Search:"+titem[1].trim();
	            	    		 else if (nRG==1)
	            	    			 history[i]="Search NT:"+titem[1].trim();
	            	    		 else if (nRG==2)
	            	    			 history[i]="Search OT:"+titem[1].trim();
	            	    		 else if (nRG==3)
	            	    			 history[i]="Search Range:"+titem[1].trim();
	            	    			 
	            	    	 	}
	            	    	else if (bpt==18)
	            	    		 history[i]=booklist[bpt]+" "+msg_per+
	            	    			 Integer.parseInt(titem[1].trim())+msg_chap_song;
	            	    	 else
	            	    		 history[i]=booklist[bpt]+" "+msg_per+
	        	    			 		Integer.parseInt(titem[1].trim())+msg_chap;
	            	     }
	            	 history[tmp.length]=clear_history;
            	     }
            	 catch(Exception ee)//if trouble happens clear history
            	 	{
            		 history=new String[1];
            		 history[0]=clear_history;
            		 settings.edit()
               		.putString("history","")
         				.apply();
            	 	}
            	 showdialog();
            	 
                }
             };
             private Button.OnClickListener do_setup = new Button.OnClickListener()
             {
              public void onClick(View v)
                 {
            	  runOnUiThread(new Runnable(){
                      public void run()
                      	{
                    	  openOptionsMenu();
                      	}
                       });
             	 
                 }
              };
           Dialog listDialog,selectDialog,gsetupDialog,memoDialog;
           ListView b_select,c_select,s_select;
          
          private  void seldialog()
           {
               selectDialog = new Dialog(this);
               selectDialog.setTitle(msg_select_bible);
               LayoutInflater inflater = getLayoutInflater();
               View aselect;
               aselect = inflater.inflate(R.layout.main_sec, null);
               selectDialog.setContentView(aselect);
               b_select = (ListView) selectDialog.findViewById(R.id.book);
           		b_select.setFocusable(true);
           		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1,booklist);  
           		b_select.setAdapter(adapter);
           		if (book_pt>=0 && book_pt<66)
              	  b_select.setSelection(book_pt);
           		else 
           			{
           			book_pt=0;
           			b_select.setSelection(book_pt);
           			}
           		
                b_select.setOnItemClickListener(new bSelectedListener());  
                b_select.setVisibility(View.VISIBLE);
                b_select.setTextFilterEnabled(true);
                b_select.setChoiceMode( ListView.CHOICE_MODE_SINGLE );
                c_select = (ListView) selectDialog.findViewById(R.id.ask_chap);
                String[] chaplist=new String[book_chap[0]];
                
                for (int i=0;i<book_chap[0];i++)
              		  chaplist[i]=(i+1)+msg_chap;
            	 	adapter_chap = new ArrayAdapter<String>(now_context, android.R.layout.simple_list_item_1,chaplist);  
            	 	c_select.setAdapter(adapter_chap);	 	
            	 	c_select.setOnItemClickListener(new cSelectedListener());
            	 	c_select.setVisibility(View.VISIBLE);
            	 	c_select.setTextFilterEnabled(true);
            	 	c_select.setChoiceMode( ListView.CHOICE_MODE_SINGLE );
            		  s_select = (ListView) selectDialog.findViewById(R.id.ask_sec);
            		  int sec_cnt=10;
                    
           	 	     	String[] seclist=new String[sec_cnt];
           	 	     	for (int i=0;i<sec_cnt;i++)
                      		  seclist[i]=(i+1)+msg_sec;
                    ArrayAdapter<String> adapter_sec = new ArrayAdapter<String>(now_context, android.R.layout.simple_list_item_1,seclist);  
                	 	s_select.setAdapter(adapter_sec);	 	
                	 	s_select.setOnItemClickListener(new sSelectedListener());
                	 	s_select.setVisibility(View.VISIBLE);
                	 	s_select.setTextFilterEnabled(true);
                	 	s_select.setChoiceMode( ListView.CHOICE_MODE_SINGLE );
               selectDialog.setCancelable(true);
               //smode=0;
    	 
    	   		SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
    	   		settings.edit()
    	   		.putString("smode", ""+smode)
    	   		.apply();
               selectDialog.show();
           }
          @TargetApi(android.os.Build.VERSION_CODES.HONEYCOMB)
          public void setZoomControlGone(WebView view){
        	    Class<?> classType;
        	    Field field;
        	    try {

        	        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.HONEYCOMB)
        	        	view.getSettings().setDisplayZoomControls(false);
        	        else
        	           {
        	        	     classType = WebView.class;
            	        field = classType.getDeclaredField("mZoomButtonsController");
            	        field.setAccessible(true);
        	        		ZoomButtonsController mZoomButtonsController = new ZoomButtonsController(view);
        	        		mZoomButtonsController.getZoomControls().setVisibility(View.GONE);
        	           
        	        		try {
        	        			field.set(view, mZoomButtonsController);
        	        		} catch (IllegalArgumentException e) {
        	        			e.printStackTrace();
        	        		} catch (IllegalAccessException e) {
        	        			e.printStackTrace();
        	        		}
        	           }
        	    } catch (SecurityException e) {
        	        e.printStackTrace();
        	    } catch (NoSuchFieldException e) {
        	        e.printStackTrace();
        	    }
        	}

           private void showdialog()
             {
                 listDialog = new Dialog(this);
                 listDialog.setTitle(msg_history);
                  LayoutInflater li = (LayoutInflater) this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                  View v = li.inflate(R.layout.history, null, false);
                  listDialog.setContentView(v);
                  listDialog.setCancelable(true);
                  ListView list1 = (ListView) listDialog.findViewById(R.id.histlist);
                  
                  list1.setOnItemClickListener(new do_hist());
                  list1.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1, history));
                  //now that the dialog is set up, it's time to show it
                  listDialog.show();
             }
             int atmp;
           class do_hist implements OnItemClickListener{  
            	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3)
            	 	{
                       atmp=arg2;
                 AlertDialog.Builder builder = new AlertDialog.Builder(CBOLbibleActivity.this);
                 if(!history[atmp].equals(clear_history))
                 		{
                	 	SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
                	   String str=settings.getString("history", "");
                	   if (str.length()>=0)	
		             	      {
		             	    	String []tmp=str.split(",");
		             	    	str=tmp[atmp];
		             	    	String ttmp[]=str.split("_");
		             	    	mhist.add(0,"1_"+str);
		                 	mhist.setSize(50);
		             	    	int ibook_pt;
		             	    	try{
		             	            ibook_pt=Integer.parseInt(ttmp[0].trim());
		             	    	    }
		             	    	catch (Exception ee)
		             	    	    {
		             	    	    	ibook_pt=1;
		             	    	    }
	             	    	     wv.clearCache(true);
	             	    	     buttonbar.startAnimation(slideDownOut);
		             	   		   buttonbar.clearFocus();
		             	   			buttonbar.setVisibility(View.GONE);
	             	    	     wv.requestFocus();
		             	      if (ibook_pt==-3)
		             	            { 
		             	    	   listDialog.cancel();
		             	    	   pd = ProgressDialog.show(arg1.getContext(), "Searching", "Searching...",true,true);
		             	    	   pupdate();
		             	    	   psec=0;sec=0;
			                      // wv.loadUrl("file:///android_asset/search.html");
			                       wv.loadUrl("javascript:setcolor(\"#"+String.format("%06x",web_fcolor)+"\");");
		                          wv.loadUrl("javascript:showtxt(\""+bible_tool.proc_html(sproc.search(ttmp[1],Integer.parseInt(ttmp[5]),Integer.parseInt(ttmp[2]),
		                        		  Integer.parseInt(ttmp[3]),Integer.parseInt(ttmp[4]),Integer.parseInt(ttmp[6])))+"\")");
		                          in_search=true;
		                          
		                          bot_search.setText(msg_go_text);
		                          for(int i=0;i<tmp.length;i++)
	             	    	    		   {
		                        	  if (i>=20) break;
		                        	  if (i!=atmp)
		                        		  str=str+","+tmp[i];
	             	    	    		   }
		                          smode=1;
		                          settings.edit()
					     	   		.putString("smode", ""+smode)
					     	   		.apply();
						            settings.edit()
						     			.putString("history", str)
						     			.apply();
						             settings.edit()
						     			.putString("book_pt", ""+book_pt)
						     			.apply();
						          	   settings.edit()
						        			.putString("chap", ""+chap)
						        			.apply();
		                        pd.dismiss();
		                        
		             	            }
		             	      else
		             	            {
		             	    	  book_pt=Integer.parseInt(ttmp[0].trim());
		             	    	  chap=Integer.parseInt(ttmp[1].trim());
		             	    	  for(int i=0;i<tmp.length;i++)
		             	    	    	{
		             	    		  if (i>=20) break;
		             	    		  if (i!=atmp)
		             	    			  str=str+","+tmp[i];
		             	    	    	}
		             	    	   query_db();
				                  in_search=false;
			                	   bot_search.setText(msg_go_search);
				                  smode=1;
				                  settings.edit()
					     	   		.putString("smode", ""+smode)
					     	   		.apply();
						            settings.edit()
						     			.putString("history", str)
						     			.apply();
						             settings.edit()
						     			.putString("book_pt", ""+book_pt)
						     			.apply();
						          	   settings.edit()
						        			.putString("chap", ""+chap)
						        			.apply();
						          	listDialog.cancel();
		             	            }
		             	     }
                	   wv.scrollTo(0, 0);
                     
		          	   return;
                 		}
                 builder.setMessage(msg_goto+history[arg2])
                            .setPositiveButton("OK ", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                		
                                dialog.dismiss();
                                listDialog.cancel();
                                SharedPreferences settings = getSharedPreferences("CBOL_bible", 0);
                          	 if(history[atmp].equals(clear_history))
                          	 		{
                          		settings.edit()
                          		.putString("history","")
                    				.apply();
                          				return;
                          	 		}
                          	  
          
                            }
                        });
                 builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                          dialog.dismiss();
                          listDialog.cancel();
          
                        }
                    });
          
                 AlertDialog alert = builder.create();
                 alert.setTitle("Go To:");
                 alert.show();
            	 	}


             }


           
	}
