package cbol.CBOLbibleActivity;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Handler;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class psndic implements Button.OnClickListener
{
	Dialog sndicDialog;
   Button snd_go,snd_prev,snd_next,snd_ok,snd_appear;
   TextView tx;
   EditText nsn;
	CBOLbibleActivity ucc;
    int bpt;
    String sntmp;
	//private Handler mHandler = new Handler();
	public psndic(CBOLbibleActivity cc,View v,String sn,int book_pt,String msg)
	{
		sndicDialog = new Dialog(cc);
	   
      ucc=cc;
      sndicDialog.setContentView(v);
      sndicDialog.setCancelable(true);
      //now process
      snd_prev=(Button)v.findViewById(R.id.snd_prev);
      snd_next=(Button)v.findViewById(R.id.snd_next);
      snd_go=(Button)v.findViewById(R.id.snd_go);
      snd_ok=(Button)v.findViewById(R.id.snd_ok);
      snd_appear=(Button)v.findViewById(R.id.snd_appear);
      tx=(TextView)v.findViewById(R.id.snd_tx);
      nsn=(EditText)v.findViewById(R.id.snd_nsn);
      sndicDialog.setTitle(sn);
      nsn.setText(sn);
      bpt=book_pt;
      sntmp=sn;
      tx.setMovementMethod(new ScrollingMovementMethod());
      tx.setHorizontallyScrolling(true);
    	tx.setTextSize(ucc.Tsize);
    	tx.setTextColor(ucc.text_fcolor);
    	tx.setBackgroundColor(ucc.text_bcolor);
    	tx.setText(msg);
      snd_prev.setOnClickListener(this);
      snd_next.setOnClickListener(this);
      snd_go.setOnClickListener(this);
      snd_ok.setOnClickListener(this);
      snd_appear.setOnClickListener(this);
      sndicDialog.show();
	}

	public void onClick(View arg0) {
		// TODO Auto-generated method stub
		if (arg0==snd_go)
		{
			try{
				tx.setText(ucc.sproc.sn(nsn.getText().toString(),bpt)); 
				sntmp=nsn.getText().toString();
			}
			catch(Exception ee){nsn.setText(sntmp);};
			sndicDialog.setTitle(sntmp);
		}
		else if (arg0==snd_prev)
		{
			try{
                char check = sntmp.charAt(sntmp.length() - 1);
                int x;
                if (check >= 'a' && check <= 'z')
                    x=Integer.parseInt(sntmp.substring(0,sntmp.length()-1));
                else
				   x=Integer.parseInt(sntmp);
				x=x-1;
				if (x<0) x=0;
				nsn.setText(""+x);
				sntmp=""+x;
				tx.setText(ucc.sproc.sn(""+x,bpt));
			}
			catch(Exception ee){nsn.setText(sntmp);};
			sndicDialog.setTitle(sntmp);
		}
		else if (arg0==snd_next)
		{
			try{
                char check = sntmp.charAt(sntmp.length() - 1);
                int x;
                if (check >= 'a' && check <= 'z')
                    x=Integer.parseInt(sntmp.substring(0,sntmp.length()-1));
                else
                    x=Integer.parseInt(sntmp);
				x=x+1;
				if (x>=10000) x=0;
				nsn.setText(""+x);
				sntmp=""+x;
				tx.setText(ucc.sproc.sn(""+x,bpt));
			}
			catch(Exception ee){nsn.setText(sntmp);};
			sndicDialog.setTitle(sntmp);
		}
		else if (arg0==snd_ok)
		{
			sndicDialog.dismiss();
		}
		else if (arg0==snd_appear)
		{
			
			ucc.runOnUiThread(new Runnable(){
                public void run()
                	{
             	   tx.setText("Searching......");
             	   int tmpsnid;
             	  sndicDialog.dismiss();
             	  if (bpt<39) tmpsnid=2;
             	  else tmpsnid=1;
             	  ucc.sndic_search(sntmp,tmpsnid);
                	}
                 });
	    	 
		}
	}
}
