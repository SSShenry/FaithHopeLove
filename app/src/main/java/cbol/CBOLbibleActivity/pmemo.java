package cbol.CBOLbibleActivity;

import java.util.regex.Pattern;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.Time;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

public class pmemo implements Button.OnClickListener
{
	Dialog memoDialog;
	Button mprev,mnext,mleave,mmail;
	TextView mmsg;
	EditText mmemo;
	int book_pt;
	String memo_time;
	SharedPreferences settings;
	CBOLbibleActivity ucc;
	String Email[];
	private Handler mHandler = new Handler();
	public pmemo(CBOLbibleActivity cc,View v)
	{
		memoDialog = new Dialog(cc);
	   
      ucc=cc;
      memoDialog.setContentView(v);
      memoDialog.setCancelable(true);
      //now process
      mprev=(Button)v.findViewById(R.id.mprev);
      mnext=(Button)v.findViewById(R.id.mnext);
      mleave=(Button)v.findViewById(R.id.mleave);
      mmail=(Button)v.findViewById(R.id.mmail);
      mmemo=(EditText)v.findViewById(R.id.memo);
      mmsg=(TextView)v.findViewById(R.id.mmsg);
      mprev.setOnClickListener(this);
      mnext.setOnClickListener(this);
      mleave.setOnClickListener(this);
      mmail.setOnClickListener(this);
      mmemo.addTextChangedListener(//Auto Save
    		  new TextWatcher() {
				public void afterTextChanged(Editable s) {
					// TODO Auto-generated method stub
					Time t = new Time(); 
					t.setToNow(); 
					int y = t.year; // 年
					int m = t.month; // 月
					int d = t.monthDay; // 日
					int h = t.hour; // 0 ~ 23，也就是24時制
					int min= t.minute; // 分
					int sec= t.second; // 分
					settings.edit().putString("memo"+book_pt,mmemo.getText().toString()).apply();
					 settings.edit().putString("memo_time"+book_pt,y+"/"+m+"/"+d+" "+h+":"+min+":"+sec).apply();
					 mmsg.setText(CBOLbibleActivity.msg_mtime+settings.getString("memo_time"+book_pt, ""));
				}

				public void beforeTextChanged(CharSequence s, int start,
						int count, int after) {
					// TODO Auto-generated method stub
					
				}

				public void onTextChanged(CharSequence s, int start,
						int before, int count) {
					// TODO Auto-generated method stub
					
				}
    	    
    	    
    	  });
      settings = cc.getSharedPreferences("CBOL_bible", 0);
      book_pt=Integer.parseInt(settings.getString("book_pt", "0"));
      book_pt=Integer.parseInt(settings.getString("book_pt", "0"));
      memoDialog.setTitle(CBOLbibleActivity.booklist[book_pt]+" "+CBOLbibleActivity.msg_memo);
      mmsg.setText(CBOLbibleActivity.msg_mtime+settings.getString("memo_time"+book_pt, ""));
      mmemo.setText(settings.getString("memo"+book_pt, ""));
      mmemo.setSelection(mmemo.getText().length());
      ToggleButton PressButton=(ToggleButton) v.findViewById(R.id.isPress);
       int isPress=Integer.parseInt(settings.getString("isMemo", "1"));
       if (isPress==1)
    	   PressButton.setChecked(true);
       else 
    	   PressButton.setChecked(false);
		 
       PressButton.setOnCheckedChangeListener(
				 new ToggleButton.OnCheckedChangeListener() { 
			    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
			        SharedPreferences settings = ucc.getSharedPreferences("CBOL_bible", 0);
			        if (isChecked) 
			        {
			        	 settings.edit()
					       	.putString("isMemo", "1")
					       	.apply();
			        	 ucc.is_memo=1;
			        }
			        else
			        {
			        	 settings.edit()
					       	.putString("isMemo", "0")
					       	.apply();
			        	 ucc.is_memo=0;
			        }
			    }
			});
       memoDialog.show();


	
	}
	public void onClick(View arg0) {
		Time t = new Time(); 
		t.setToNow(); 
		int y = t.year; // 年
		int m = t.month; // 月
		int d = t.monthDay; // 日
		int h = t.hour; // 0 ~ 23，也就是24時制
		int min= t.minute; // 分
		int sec= t.second; // 分
		 if (arg0==mleave)
			 memoDialog.dismiss();
		 else if (arg0==mprev)
		 {
			 if (!mmemo.getText().toString().equals(settings.getString("memo"+book_pt, "")))
			 {
				 settings.edit().putString("memo"+book_pt,mmemo.getText().toString()).apply();
				 settings.edit().putString("memo_time"+book_pt,y+"/"+m+"/"+d+" "+h+":"+min+":"+sec).apply();
			 }
			 book_pt=book_pt-1;
			 if (book_pt<0) book_pt=0;
			 memoDialog.setTitle(CBOLbibleActivity.booklist[book_pt]+" "+CBOLbibleActivity.msg_memo);
			 mmsg.setText(CBOLbibleActivity.msg_mtime+settings.getString("memo_time"+book_pt, ""));
		    mmemo.setText(settings.getString("memo"+book_pt, ""));
		 }
		 else if (arg0==mnext)
		 {
			 
			 if (!mmemo.getText().toString().equals(settings.getString("memo"+book_pt, "")))
			 {
				 settings.edit().putString("memo"+book_pt,mmemo.getText().toString()).apply();
				 settings.edit().putString("memo_time"+book_pt,y+"/"+m+"/"+d+" "+h+":"+min+":"+sec).apply();
			 }
			 book_pt=book_pt+1;
			 if (book_pt>=CBOLbibleActivity.booklist.length) book_pt=CBOLbibleActivity.booklist.length-1;
			 memoDialog.setTitle(CBOLbibleActivity.booklist[book_pt]+" "+CBOLbibleActivity.msg_memo);
			 mmsg.setText(CBOLbibleActivity.msg_mtime+settings.getString("memo_time"+book_pt, ""));
		    mmemo.setText(settings.getString("memo"+book_pt, ""));
		 }
		 else if (arg0==mmail)
		 {
			 Email=new String[1]; 
			 Account[] accounts = AccountManager.get(ucc).getAccounts();
			 for (Account account : accounts) {
			     if (account.name.indexOf('@')>0 && account.name.indexOf('.')>0) {
			         Email[0] = account.name;
			         break;
			     }
			 }     
        	 Intent i = new Intent(Intent.ACTION_SEND);
  			 i.setType("message/rfc822");
  			 i.putExtra(Intent.EXTRA_EMAIL  , Email);
  			 String tmpa;
  			 if (book_pt<9)
  				 tmpa="0"+(book_pt+1)+"_";
  			 else 
  				 tmpa=(book_pt+1)+"_";
  			 //i.putExtra(Intent.EXTRA_SUBJECT, tmpa+CBOLbibleActivity.booklist[book_pt]+" "+CBOLbibleActivity.msg_memo);
  			 //i.putExtra(Intent.EXTRA_TEXT   , mmemo.getText().toString());
			 i.putExtra(Intent.EXTRA_SUBJECT, "ALL "+CBOLbibleActivity.msg_memo);
			 String outmsg="",ostmp="",osmsg="";
			 for (int ai=0;ai<66;ai++) {
				 osmsg=settings.getString("memo"+ai, "");
				 if (osmsg.length()>0){
					 ostmp=settings.getString("memo_time" + ai, "");
					 outmsg=outmsg+"\n===== "+CBOLbibleActivity.booklist[ai]+CBOLbibleActivity.msg_mtime+" "+ostmp+" =====\r\n"+osmsg;
				 }
			 }
			 i.putExtra(Intent.EXTRA_TEXT   , outmsg);
  			try {
  				//ucc.startActivity(Intent.createChooser(i, "Send mail..."));
		         ucc.startActivityForResult(Intent.createChooser(i, "Choose mail client :"),1);
  			} catch (android.content.ActivityNotFoundException ex) {
			
  				Toast.makeText(ucc, "There are no email clients installed.", Toast.LENGTH_SHORT).show();
		 		}
             
			 
		 }
		 
	}
}
	