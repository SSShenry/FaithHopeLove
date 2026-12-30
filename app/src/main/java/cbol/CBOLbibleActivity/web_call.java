package cbol.CBOLbibleActivity;


import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.text.DecimalFormat;

import android.app.ProgressDialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.Base64;
import android.webkit.WebView;
import android.widget.TextView;
import org.json.JSONObject;
import org.json.JSONArray;
public class web_call 
{
	WebView wv,wv_c;
	TextView rdic;
	SQLiteDatabase db;
	int wchap,wsec;
	String wengs;
	boolean a;
	String cans;
	ProgressDialog delayDialog;
	int NTOT;//1:NT 2:OT
     web_call(WebView wvv, TextView rr,SQLiteDatabase idb)
     {
    	 wv=wvv;
    	 rdic=rr;
    	 db=idb;
     }
    void set_tview(TextView rr)
     {
    	 rdic=rr;
     }
    public String par(String engs,int chap,int sec,int mode) 
	 {
      String content,msg="";
      String ans="";
      int state=0;
      int pt,pt1;
      int wid=-1,bid;
      String bgcolor="";
      int bgflag=0;
      boolean skip=false;
      String word="",exp="",chinesef="",sn="",pro="",wform="",orig="",remark="";

      if (mode==0 && CBOLbibleActivity.parsing_local)
    	  return db_par(engs,chap,sec);
      else   if (mode==1 && CBOLbibleActivity.comment_local)
        	  return db_comm(engs,chap,sec);

      if (!chkConnectionStatus())
      {
			return CBOLbibleActivity.str_nonet+"<a href=\"javascript:window.web_call.set_network();\">"
					+CBOLbibleActivity.str_enablenet+"</a>";
			
      }
      NTOT=-1;
      for (bid=0;bid<66;bid++)
      {
    	  if (bible_tool.ENGS[bid].equals(engs))
    	  {
    		  if (bid<39) NTOT=2;
    		  else  NTOT=1;
    		  break;
    	  }
      }
      if (NTOT==-1)
    	  return engs+" par Input Error!";
       if (mode==1)
    	   return comm(engs,chap,sec);
      int gi=0;
      try
        {
    	 
    	  if (CBOLbibleActivity.gurl.data==null)
    	    	 return "parsing read data error!";
    	 // if (1==1)
          //     return "xxxx="+CBOLbibleActivity.gurl.data.length()+CBOLbibleActivity.gurl.data;
          JSONObject pj=new JSONObject(CBOLbibleActivity.gurl.data);
          if (!pj.getString("status").equals("success")) {
              rdic.setText(CBOLbibleActivity.gurl.data);
              return "Network_Data_Error!";
          }
          int ji,rec_cnt=pj.getInt("record_count");
          JSONArray reca= pj.getJSONArray("record");
          JSONObject araw;
          for (ji=0;ji<rec_cnt;ji++) {
            araw=reca.getJSONObject(ji);
            wid=araw.getInt("wid");
            msg=araw.getString("word");
            if (NTOT==1) {
                if (msg.equals("+")) {
                    bgflag = (bgflag + 1) % 3;
                    if (bgflag == 0) bgcolor = "";
                    else if (bgflag == 1) bgcolor = "bgcolor=\"#ffff99\"";
                    else if (bgflag == 2) bgcolor = "bgcolor=\"#ffcccc\"";
                    skip = true;
                }
                String seg[] = msg.split("\\+");
                word = "";
                for (int ii = 0; ii < seg.length; ii++) {
                    if (ii % 3 == 2)
                        word = word + "(" + CBOLbibleActivity.msg_ubs + seg[ii] + ")";
                    else if (ii % 3 == 1)
                        word = word + "(" + CBOLbibleActivity.msg_wh + seg[ii] + ")";
                    else word = word + seg[ii];
                }
                msg = word;
            }
            word=msg.replaceAll("\n\n", "\n");
            word=word.replaceAll("\n", "<br/>");
            //if (android.os.Build.VERSION.SDK_INT>=android.os.Build.VERSION_CODES.KITKAT)
            //    word=word.replaceAll("%", "%25");
            if (ji==0)
                chinesef=araw.getString("chinesef");
            msg=araw.getString("exp");
            exp=msg.replaceAll("\n\n", "\n");
            exp=exp.replaceAll("\n", "<br/>");
            if (ji!=0) {
                msg = araw.getString("sn");
                sn = "<a href=\"javascript:window.web_call.sn('" + msg + "'," + bid + ");\">" + msg + "</a>";
                pro=araw.getString("pro");
                wform=araw.getString("wform");
                orig=araw.getString("orig");
                remark=araw.getString("remark");
                /******
                if (android.os.Build.VERSION.SDK_INT>=android.os.Build.VERSION_CODES.KITKAT) {
                    orig = orig.replaceAll("%", "%25");
                    remark = remark.replaceAll("%", "%25");
                }
                 ******/
            }
            if (wid==0){
                if (NTOT==2){
                    ans=ans+chinesef+" "+chap+CBOLbibleActivity.msg_chap+sec+CBOLbibleActivity.msg_sec;
                    ans=ans+CBOLbibleActivity.msg_parsing+":<div id=\"ph\" style=\"overflow:auto;\"><table border=\"1\"><tr><td>";
                    ans=ans+CBOLbibleActivity.msg_orig+"</td><td align=\"right\" class=\"g2\"><nobr>"+
                              word+"</nobr></td></tr><tr><td>"+CBOLbibleActivity.msg_translate+"</td><td><nobr>"+exp+"</nobr></td></tr>";
                    if (CBOLbibleActivity.net1_verse!=null){
                          for(int i=0;i<CBOLbibleActivity.net1_verse.length;i++)
                              if (CBOLbibleActivity.net1_verse[i].chap==chap && CBOLbibleActivity.net1_verse[i].sec==sec &&CBOLbibleActivity.net1_verse[i].engs.equals(engs))
                              {
                                  if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==2) {
                                      String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                      tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                      String []htmp=tmp.split("\n");
                                      tmp="";
                                      for(int hi=0;hi<htmp.length;hi++){
                                          tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                          //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                      }
                                      ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname + "</td>" +
                                              "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                                  }
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==1)
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==3)
                                  {
                                      String tmp_msg="";
                                      String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                      int ii,x;
                                      for (ii=0;ii<tmp.length();ii++)
                                      {
                                          x=tmp.charAt(ii);
                                          tmp_msg=tmp_msg+"&#"+x+";";
                                      }
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
                                      //ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  }
                                  else
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td>"+CBOLbibleActivity.net1_verse[i].txt+"</td></tr>";
                                  break;
                              }

                      }
                      if (CBOLbibleActivity.net2_verse!=null)
                      {
                          for(int i=0;i<CBOLbibleActivity.net2_verse.length;i++)
                              if (CBOLbibleActivity.net2_verse[i].chap==chap && CBOLbibleActivity.net2_verse[i].sec==sec&&CBOLbibleActivity.net2_verse[i].engs.equals(engs))
                              {
                                  if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==2) {
                                      String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                      tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                      String []htmp=tmp.split("\n");
                                      tmp="";
                                      for(int hi=0;hi<htmp.length;hi++){
                                          tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                          //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                      }
                                      ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname + "</td>" +
                                              "<td align=\"right\" class=\"g2\">" + tmp +"</td></tr>";
                                  }
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==1)
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==3)
                                  {
                                      String tmp_msg="";
                                      String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                      int ii,x;
                                      for (ii=0;ii<tmp.length();ii++)
                                      {
                                          x=tmp.charAt(ii);
                                          tmp_msg=tmp_msg+"&#"+x+";";
                                      }
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
                                      //ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  }
                                  else
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td>"+CBOLbibleActivity.net2_verse[i].txt+"</td></tr>";
                                  break;
                              }

                      }
                      ans=ans+"</table></div><div id=\"pb\" style=\"overflow:auto;\"><table border=\"1\">";
                      ans=ans+"<tr><td>"+CBOLbibleActivity.msg_orig+"/ "+CBOLbibleActivity.msg_sn+"/ "+
                              CBOLbibleActivity.msg_orig_orig+"</td><td>"+CBOLbibleActivity.msg_exp+"/"+
                              CBOLbibleActivity.msg_ana+"/"+CBOLbibleActivity.msg_remark+"</td></tr>";
                  }
                  else if (NTOT==1)
                  {
                      ans=ans+chinesef+" "+chap+CBOLbibleActivity.msg_chap+sec+CBOLbibleActivity.msg_sec;
                      ans=ans+CBOLbibleActivity.msg_parsing+":<div id=\"ph\" style=\"overflow:auto;\"><table border=\"1\"><tr><td>";
                      ans=ans+CBOLbibleActivity.msg_orig+"</td><td class=\"g1\"><nobr>"+
                              word+"</nobr></td></tr><tr><td>"+CBOLbibleActivity.msg_translate+"</td><td><nobr>"+exp+"</nobr></td></tr>";
                      if (CBOLbibleActivity.net1_verse!=null)
                      {
                          for(int i=0;i<CBOLbibleActivity.net1_verse.length;i++)
                              if ((CBOLbibleActivity.net1_verse[i].chap==chap && CBOLbibleActivity.net1_verse[i].sec==sec &&CBOLbibleActivity.net1_verse[i].engs.equals(engs)))
                              {

                                  if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==2) {
                                      String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                      tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                      String []htmp=tmp.split("\n");
                                      tmp="";
                                      for(int hi=0;hi<htmp.length;hi++){
                                          tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                          //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                      }
                                      ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname + "</td>" +
                                              "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                                  }
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==1)
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==3)
                                  {
                                      String tmp_msg="";
                                      String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                      int ii,x;
                                      for (ii=0;ii<tmp.length();ii++)
                                      {
                                          x=tmp.charAt(ii);
                                          tmp_msg=tmp_msg+"&#"+x+";";
                                      }
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
                                      //ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  }
                                  else
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td>"+CBOLbibleActivity.net1_verse[i].txt+"</td></tr>";
                                  break;
                              }

                      }
                      if (CBOLbibleActivity.net2_verse!=null)
                      {
                          for(int i=0;i<CBOLbibleActivity.net2_verse.length;i++)
                              if (CBOLbibleActivity.net2_verse[i].chap==chap && CBOLbibleActivity.net2_verse[i].sec==sec&&CBOLbibleActivity.net2_verse[i].engs.equals(engs))
                              {
                                  if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==2) {
                                      String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                      tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                      String []htmp=tmp.split("\n");
                                      tmp="";
                                      for(int hi=0;hi<htmp.length;hi++){
                                          tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                          //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                      }
                                      ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname + "</td>" +
                                              "<td align=\"right\" class=\"g2\">" + tmp +"</td></tr>";
                                  }
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==1)
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==3)
                                  {
                                      String tmp_msg="";
                                      String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                      int ii,x;
                                      for (ii=0;ii<tmp.length();ii++)
                                      {
                                          x=tmp.charAt(ii);
                                          tmp_msg=tmp_msg+"&#"+x+";";
                                      }
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
                                      //ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
                                  }
                                  else
                                      ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td>"+CBOLbibleActivity.net2_verse[i].txt+"</td></tr>";
                                  break;
                              }

                      }
                      ans=ans+"</table></div><div id=\"pb\" style=\"overflow:auto;\"><table border=\"1\">";
                      ans=ans+"<tr><td>"+CBOLbibleActivity.msg_orig+"/ "+CBOLbibleActivity.msg_sn+"/ "+
                              CBOLbibleActivity.msg_orig_orig+"</td><td>"+CBOLbibleActivity.msg_exp+"/"+
                              CBOLbibleActivity.msg_pro+"/"+CBOLbibleActivity.msg_ana+"/"+CBOLbibleActivity.msg_remark+"</td></tr>";
                  }
              }
              else{
                  if (NTOT==2)
                      ans=ans+"<tr><td align=\"right\"><div class=\"g2\"><nobr>"+word+"</nobr></div>"+sn+"<div class=\"g2\"><nobr>"+
                              orig+"</nobr></div></td><td>"+exp+"<br/>"+
                              wform+"/"+remark+"</td></tr>";
                  else if (NTOT==1)
                  {
                      if (skip==false)
                          ans=ans+"<tr "+bgcolor+"><td><div class=\"g1\"><nobr>"+word+"</nobr></div>"+sn+"<div class=\"g1\"><nobr>"+
                                  orig+"</nobr></div></td><td>"+exp+"<br/>"+pro+"/"+
                                  wform+"/"+remark+"</td></tr>";
                      skip=false;
                  }
              }
          }//for

            return ans+"</table></div>&nbsp;&nbsp;<a href=\"javascript:window.web_call.wmemo();\">"+CBOLbibleActivity.msg_memo+"</a>";
        }//try
        catch(Exception e){
    	    return CBOLbibleActivity.str_nonet+"<a href=\"javascript:window.web_call.set_network();\">"
		      +CBOLbibleActivity.str_enablenet+"</a>"+e+" "+e.getStackTrace()[0];

		//return "<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\"></head><body>此功能需要使用網路，請<a href=\"#\" onclick=\"window.web_call.set_network();\">打開網路連線才能使用</a></body></html>";
        }
	 }
    public String db_comm(String engs,int chap,int sec) 
    {
    	String ans="";
    	String title="",com_text="";
    	Cursor cursor,cursor_main;
    	String chinesef;
    	int bchap,bsec,echap,esec,eid,tag;
    	int chsec=chap*1000+sec;
        JSONArray resSet = new JSONArray();
        JSONObject row = new JSONObject();
        int rec_cnt=0;
    	try
    	{
	    	cursor = CBOLbibleActivity.db_comment.rawQuery(
	    			  "select A.engs,A.bchap,A.bsec,A.echap,A.esec,A.txt,A.id,A.tag from comment as A where A.tag<4 and A.engs='"
	    			  +engs+"' and A.bchap*1000+A.bsec<="+chsec+" and A.echap*1000+A.esec>="+chsec+" order by A.tag asc", null);
	          		cursor_main = CBOLbibleActivity.db.rawQuery(
	          	  			  "select main.chineses,main.chinesef,main.id from main where engs='"+engs+"'", null);
	      if (cursor.getCount() > 0) {
	    	  cursor.moveToFirst();
	    	  cursor_main.moveToFirst();
	    	  rec_cnt=cursor.getCount();
	    	  for(int i=0; i<cursor.getCount(); i++) 
				{
				       chinesef=cursor_main.getString(1);
			    	   eid=cursor_main.getInt(2);
			    	   bchap=cursor.getInt(1);
			    	   bsec=cursor.getInt(2);
			    	   echap=cursor.getInt(3);
			    	   esec=cursor.getInt(4);
			    	   com_text=cursor.getString(5);
			    	   tag=cursor.getInt(7);

			    	   if (tag==1)
			    	    	title="CBOL"+CBOLbibleActivity.msg_comm+":";
			    	   else if (tag==2)
			    		   title="isa"+CBOLbibleActivity.msg_comm+":";
			    	   else if (tag==3)
			    		   title="FHL"+CBOLbibleActivity.msg_comm+":";
			    	   else if (tag==4)
			    		   title="TSK"+CBOLbibleActivity.msg_comm+":";
			    	   com_text=com_text.replaceAll("\r\n", "\n");
			    	   com_text=com_text.replaceAll("\n\n", "\n");
			    	   if (eid==19)
			    	    	  title=title+" "+chinesef+" "+bchap+CBOLbibleActivity.msg_chap_song+bsec+CBOLbibleActivity.msg_sec+" -- "+echap+CBOLbibleActivity.msg_chap_song+esec+CBOLbibleActivity.msg_sec;
			    	   else
			    		   title=title+" "+chinesef+" "+bchap+CBOLbibleActivity.msg_chap+bsec+CBOLbibleActivity.msg_sec+" -- "+echap+CBOLbibleActivity.msg_chap+esec+CBOLbibleActivity.msg_sec;
                        /*********************
			    	   if (tag==3)
			    	   	ans=ans+""+title+CBOLbibleActivity.msg_comm+":<br/>"+align(com_text)+"<br/>";
			    	   else
				    	   	ans=ans+""+title+CBOLbibleActivity.msg_comm+":<br/><pre>"+com_text.replaceAll("\n", "<br/>")+"</pre><br/>";
                         *****************/
                    if (tag==3) com_text= align(com_text);
                    else com_text=com_text.replaceAll("\n", "<br/>");
                    row.put("chinesef", cursor_main.getString(1));
                    row.put("eid", cursor_main.getInt(2));
                    row.put("bchap", cursor.getInt(1));
                    row.put("bsec", cursor.getInt(2));
                    row.put("echap", cursor.getInt(3));
                    row.put("esec", cursor.getInt(4));
                    row.put("com_text", bible_tool.link_ref(com_text,engs));
                    row.put("tag", cursor.getInt(7));
                    row.put("title",title);
                    resSet.put(row);
			    	  cursor.moveToNext();
				}
			    	  cursor.close();
	    	  cursor = CBOLbibleActivity.db_comment.rawQuery(
	    			  "select A.engs,A.bchap,A.bsec,A.echap,A.esec from comment as A where A.engs='"
	    			  +engs+"' and A.tag=3 and A.bchap*1000+A.bsec>"+chsec+" order by A.bchap*1000+A.bsec asc limit 1 ", null);
	    	  if (cursor.getCount() > 0) {
	    		  cursor.moveToFirst();
				  CBOLbibleActivity.nchap=cursor.getInt(1);
				  CBOLbibleActivity.nsec=cursor.getInt(2);
	    	  }
	    	  else 
	    	  {
			 		CBOLbibleActivity.nchap=-1;
			 		CBOLbibleActivity.nsec=-1;
	    	  }
	    	  cursor.close();
	    	  cursor = CBOLbibleActivity.db_comment.rawQuery(
	    			  "select A.engs,A.bchap,A.bsec,A.echap,A.esec from comment as A where A.engs='"
	    			  +engs+"' and A.tag=3 and A.echap*1000+A.esec<"+chsec+" order by A.echap*1000+A.esec desc limit 1 ", null);
	    	  if (cursor.getCount() > 0) {
	    		  cursor.moveToFirst();
				  CBOLbibleActivity.pchap=cursor.getInt(1);
				  CBOLbibleActivity.psec=cursor.getInt(2);
	    	  }
	    	  else 
	    	  {
			 		CBOLbibleActivity.pchap=-1;
			 		CBOLbibleActivity.psec=-1;
	    	  }	  
	      }
	     else
	     {
	    	 cursor.close();
	    	 cursor_main.close();
	    	 //return "select A.engs,A.bchap,A.bsec,A.echap,A.esec,A.txt,A.id from comment as A where A.engs='"
			 // +engs+"' and A.tag=3 and A.bchap*1000+A.bsec<="+chsec+" and A.echap*1000+A.esec>="+chsec;
	    	  return CBOLbibleActivity.msg_nodata;
	     }
	       cursor.close();
	 	   cursor_main.close();
    	}//try
	      catch (Exception ee)
	      {
	    	  ans="";
	    	  CBOLbibleActivity.comment_local=false;
	    	  if (CBOLbibleActivity.db_comment!=null && CBOLbibleActivity.db_comment.isOpen())
	    		  CBOLbibleActivity.db_comment.close();
		     (new File(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"comment.db")).delete();
		     (new File(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"comment.zip")).delete();
	      }
    	//rebuild ans;
        try {
            for (int ji = 0; ji < rec_cnt; ji++) {
                row = resSet.getJSONObject(ji);
                com_text = row.getString("com_text");
                title = row.getString("title");
                ans = ans + "" + title + CBOLbibleActivity.msg_comm + ":<br/>" +align(com_text);
            }
        }
        catch (Exception e){
            ans="Data Error";}
    	return to_utf(ans)+"<br/>&nbsp;&nbsp;<a href=\"javascript:window.web_call.wmemo();\">"+CBOLbibleActivity.msg_memo+"</a>";
    }
    private String align(String txt)
    {
    	String Seg[]=CBOLbibleActivity.delem;
    	String line[]=txt.split("\n");
    	int pre_space=0;
    	int i,pt,hit=0;
    	String msg="";
    	String aline="";
    	String pad="";
    	int em=0;
    	boolean flag=true;
    	for (i=0;i<line.length;i++)
    	{
    		if (line[i].trim().length()==0 && flag) continue;
    		flag=false;
    		hit=-1;
    		line[i]=line[i].replaceAll("\t","    ");
    		for (pt=0;pt<Seg.length;pt++)
    		{
    			hit=line[i].indexOf(" "+Seg[pt]);
    			if (hit>=0)
    			{
    				em=Seg[pt].length()+pre_space/3-1;
    				break;
    			}
    		}
    		if (hit>=0)
    		{
    			msg=msg+"<p style=\"text-indent: -"+em+"em;margin-left:"+em+"em;margin-down:-"+CBOLbibleActivity.Tsize+"px;\">"+aline+"</p>";
    			for (pt=0;pt<line[i].length();pt++) //去掉一開始的空白
    				if (line[i].charAt(pt)!=' ') break;
    			pre_space=pt-1;
    			pad="";

    			for (pt=0;pt<pre_space;pt++)
    				pad=pad+"&nbsp;";

    			aline=pad+line[i].trim();
    		}
    		else
    			aline=aline+line[i].trim();
    	}
    	line=null;
		msg=msg+"<p style=\"text-indent: -"+em+"em;margin-left:"+em+"em;margin-down:-"+CBOLbibleActivity.Tsize+"px;\">"+aline+"</p>";
    	//msg=msg+aline+"<br/>";
        int npt=msg.indexOf("SN");
        int Gpt=0;
        while (npt>=0) {
            if (msg.charAt(npt+2)=='G') Gpt=42;
            else if (msg.charAt(npt+2)=='H') Gpt=2;
            else Gpt=-1;
            if (Gpt>0) {
                msg = msg.substring(0, npt) +
                        "<a href=\"javascript:window.web_call.sn('" + msg.substring(npt + 3, npt+8) + "'," + Gpt + ");\">" + msg.substring(npt+2, npt+8) + "</a>" +
                        msg.substring(npt + 8);
            }
            else msg = msg.substring(0, npt) +msg.substring(npt + 2);
            npt=msg.indexOf("SN");
        }
    	return msg;
    }
    public String to_utf(String input){
         if (input==null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : input.toCharArray())
                b.append("\\u").append(String.format("%04X", (int) c));
        return b.toString();
    }
    public String db_par(String engs,int chap,int sec) 
    {
    	Cursor cursor,cursor_main;
    	String ans="",msg="";
        int wid=-1,id,bid;
        String bgcolor="";
        int bgflag=0;
        boolean skip=false;
        String word="",exp="",chinesef="",sn="",pro="",wform="",orig="",remark="";

        NTOT=-1;
        for (bid=0;bid<66;bid++) {
      	  if (bible_tool.ENGS[bid].equals(engs)) {
      		  if (bid<39) NTOT=2;
      		  else  NTOT=1;
      		  break;
      	  	}
        }
        if (NTOT==-1)
      	  return engs+" db par Input Error!";
        try
        {

	        if (NTOT==2) {

	        		cursor = CBOLbibleActivity.db_parsing.rawQuery(
	  			  "select A.id, A.engs, A.chap, A.sec, A.wid, A.word, A.sn, A.pro, A.wform, A.orig, A.exp, A.remark, A.username, A.modtime from lparsing as A where A.engs='"
	  			  +engs+"' and A.chap="+chap+" and A.sec="+sec+" order by A.sec,A.wid", null);

	        		cursor_main = CBOLbibleActivity.db.rawQuery(
	        	  			  "select main.chineses,main.chinesef from main where engs='"+engs+"'", null);
	        }
	  	  	else
	  	  	{
	  		  cursor = CBOLbibleActivity.db_parsing.rawQuery(
	      			  "select A.id, A.engs, A.chap, A.sec, A.wid, A.uword, A.sn, A.pro, A.wform, A.orig, A.exp, A.remark, A.username, A.modtime from fhlwhparsing as A  where A.engs='"
	      			  +engs+"' and A.chap="+chap+" and A.sec="+sec+" order by A.sec,A.wid", null);

	  		  cursor_main = CBOLbibleActivity.db.rawQuery(
		  			  "select main.chineses,main.chinesef from main where engs='"+engs+"'", null);
	  	  	}
	        ans="";
	  	  		if (cursor.getCount() > 0) {   
	  	  			//wid==0
				   cursor.moveToFirst();
				   cursor_main.moveToFirst();
				   id=cursor.getInt(0);
				    engs=cursor.getString(1);
				    chap=cursor.getInt(2);
				   sec=cursor.getInt(3);
				   wid=cursor.getInt(4);
				   msg=cursor.getString(5).replaceAll("<", "&lt;").replaceAll(">", "&gt;");;
				   if (NTOT==1)
					{
						String seg[]=msg.split("\\+");
						word="";
						for (int ii=0;ii<seg.length;ii++)
						{
							if (ii%3==2)
								word=word+"("+CBOLbibleActivity.msg_ubs+seg[ii]+")";
							else if (ii%3==1)
								word=word+"("+CBOLbibleActivity.msg_wh+seg[ii]+")";
							else word=word+seg[ii];
						}
						msg=word;
					}
				   word=msg;
				   if (word==null) word="";
				   word=word.replaceAll("\n\n", "\n");
				   word=word.replaceAll("\n", "<br/>");
                    /*****/
				   if (NTOT==1){
						word=word.replaceAll("s(\\s)", "\"$1");
						word=word.replaceAll("s([,.:;}{)])", "\"$1");
						word=word.replaceAll("s$", "\"");
				   }
                     /*****/
				   word=to_utf(word);
				   sn=cursor.getString(6);	   
				   wform=bible_tool.heb_par(cursor.getString(8));
				   if (cursor.getString(9)==null)
				       orig="";
				   else
				        orig=cursor.getString(9).replaceAll("<", "&lt;").replaceAll(">", "&gt;");//.replaceAll("%", "%25");

				   if (NTOT==1)
				   {
					   orig=orig.replaceAll("s(\\s)", "\"$1");
					   orig=orig.replaceAll("s([,.:;}{)])", "\"$1");
					   orig=orig.replaceAll("s$", "\"");
				   }
				   orig=to_utf(orig);
				   exp=bible_tool.heb_par(cursor.getString(10));
				   exp=exp.replaceAll("\n\n", "\n");
				   exp=exp.replaceAll("\n", "<br/>");
				   remark=bible_tool.heb_par(cursor.getString(11));
				   chinesef=cursor_main.getString(1);

				  if (NTOT==2)
				  {
			          ans=ans+chinesef+" "+chap+CBOLbibleActivity.msg_chap+sec+CBOLbibleActivity.msg_sec;
			          ans=ans+CBOLbibleActivity.msg_parsing+":<div id=\"ph\" style=\"overflow:auto;\"><table border=\"1\"><tr><td>";
                      ans=ans+CBOLbibleActivity.msg_orig+"</td><td align=\"right\" class=\"g2\"><nobr>"+
			    		word+"</nobr></td></tr><tr><td>"+CBOLbibleActivity.msg_translate+"</td><td><nobr>"+exp+"</nobr></td></tr>";
			    		if (CBOLbibleActivity.net1_verse!=null)
	    		        {
	    		         for(int i=0;i<CBOLbibleActivity.net1_verse.length;i++)
	    		    		  if (CBOLbibleActivity.net1_verse[i]!=null && CBOLbibleActivity.net1_verse[i].chap==chap && CBOLbibleActivity.net1_verse[i].sec==sec &&CBOLbibleActivity.net1_verse[i].engs.equals(engs))
	    		    		   {
	    				    	if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==2) {
                                    String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                    tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                    String []htmp=tmp.split("\n");
                                    tmp="";
                                    for(int hi=0;hi<htmp.length;hi++){
                                        tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                        //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                    }
                                    ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname + "</td>" +
                                            "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                                }
	    				    	else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==1)
	    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
	    				    	else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==3)
	    				    	{
	    				    		 String tmp_msg="";
		    				    		String tmp=CBOLbibleActivity.net1_verse[i].txt;
							    		int ii,x;
							    		for (ii=0;ii<tmp.length();ii++)
							    			{
							    			x=tmp.charAt(ii);
							    			tmp_msg=tmp_msg+"&#"+x+";"; 
							    			}
		    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
	    				    		//ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
	    				    	}
	    				    	else
	    		    				ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td>"+CBOLbibleActivity.net1_verse[i].txt+"</td></tr>";
	    		    				break;
	    		    		}
	    		    				
	    		      }
	    		    if (CBOLbibleActivity.net2_verse!=null)
    		          {
	    			   for(int i=0;i<CBOLbibleActivity.net2_verse.length;i++)
    		    		if (CBOLbibleActivity.net2_verse[i]!=null && CBOLbibleActivity.net2_verse[i].chap==chap && CBOLbibleActivity.net2_verse[i].sec==sec&&CBOLbibleActivity.net2_verse[i].engs.equals(engs))
    		    		   {
    		    			if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==2) {
                                String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                String []htmp=tmp.split("\n");
                                tmp="";
                                for(int hi=0;hi<htmp.length;hi++){
                                    tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                    //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                }
                                ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname + "</td>" +
                                        "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                            }
    				    	   else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==1)
    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
    				    	   else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==3)
    				    	   {
    				    		    String tmp_msg="";
                                    String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                    int ii,x;
                                    for (ii=0;ii<tmp.length();ii++)
                                        {
                                        x=tmp.charAt(ii);
                                        tmp_msg=tmp_msg+"&#"+x+";";
                                        }
		    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
    				    		//ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
    				    	   }
    				    		else
    		    				ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td>"+CBOLbibleActivity.net2_verse[i].txt+"</td></tr>";
    		    				break;
    		    		  }
    		    				
    		        }
	    		    ans=ans+"</table></div><div id=\"pb\" style=\"height:both;overflow:auto;\"><table border=\"1\">";
			    	ans=ans+"<tr><td>"+CBOLbibleActivity.msg_orig+"/ "+CBOLbibleActivity.msg_sn+"/ "+
			    		CBOLbibleActivity.msg_orig_orig+"</td><td>"+CBOLbibleActivity.msg_exp+"/"+
			    		CBOLbibleActivity.msg_ana+"/"+CBOLbibleActivity.msg_remark+"</td></tr>";
				  }
			    	else if (NTOT==1)
			    	{

			    		ans=ans+chinesef+" "+chap+CBOLbibleActivity.msg_chap+sec+CBOLbibleActivity.msg_sec;
			    		ans=ans+CBOLbibleActivity.msg_parsing+":<div id=\"ph\" style=\"overflow:auto;\"><table border=\"1\"><tr><td>";
			    		ans=ans+CBOLbibleActivity.msg_orig+"</td><td class=\"g1\"><nobr>"+
				    		word+"</nobr></td></tr><tr><td>"+CBOLbibleActivity.msg_translate+"</td><td><nobr>"+exp+"</nobr></td></tr>";
			    		if (CBOLbibleActivity.net1_verse!=null)
	    		        {
	    		    for(int i=0;i<CBOLbibleActivity.net1_verse.length;i++)
	    		    		if (CBOLbibleActivity.net1_verse[i]!=null && CBOLbibleActivity.net1_verse[i].chap==chap && CBOLbibleActivity.net1_verse[i].sec==sec &&CBOLbibleActivity.net1_verse[i].engs.equals(engs))
	    		    		   {
	    				    	if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==2) {
                                    String tmp=CBOLbibleActivity.net1_verse[i].txt;
                                    tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                    String []htmp=tmp.split("\n");
                                    tmp="";
                                    for(int hi=0;hi<htmp.length;hi++){
                                        tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                        //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                    }
                                    ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname + "</td>" +
                                            "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                                }
                                else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==1)
	    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
	    				    	else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc==3)
	    				    	{
	    				    		 String tmp_msg="";
		    				    		String tmp=CBOLbibleActivity.net1_verse[i].txt;
							    		int ii,x;
							    		for (ii=0;ii<tmp.length();ii++){
							    			x=tmp.charAt(ii);
							    			tmp_msg=tmp_msg+"&#"+x+";"; 
							    		}
		    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
	    				    		//ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net1_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
	    				    	}
	    				    	else
	    		    				ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].cname+"</td><td>"+CBOLbibleActivity.net1_verse[i].txt+"</td></tr>";
	    		    				break;
	    		    		}
	    		    				
	    		      }
	    		  if (CBOLbibleActivity.net2_verse!=null)
    		          {
	    			for(int i=0;i<CBOLbibleActivity.net2_verse.length;i++)
    		    		if (CBOLbibleActivity.net2_verse[i]!=null && CBOLbibleActivity.net2_verse[i].chap==chap && CBOLbibleActivity.net2_verse[i].sec==sec&&CBOLbibleActivity.net2_verse[i].engs.equals(engs))
    		    		   {
    		    			if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==2) {
                                String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                tmp=tmp.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
                                String []htmp=tmp.split("\n");
                                tmp="";
                                for(int hi=0;hi<htmp.length;hi++){
                                    tmp=tmp+"<nobr>"+htmp[hi]+"</nobr><br/>";
                                    //tmp=tmp+"<nobr>"+htmp[hi].replaceAll("%", "%25")+"</nobr><br/>";
                                }
                                ans = ans + "<tr><td>" + CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname + "</td>" +
                                        "<td align=\"right\" class=\"g2\">" + tmp + "</td></tr>";
                            }
                            else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==1)
    				    		ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g1\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
    				    	   else if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc==3)
    				    	   {
    				    		   String tmp_msg="";
                                    String tmp=CBOLbibleActivity.net2_verse[i].txt;
                                    int ii,x;
                                    for (ii=0;ii<tmp.length();ii++) {
                                        x=tmp.charAt(ii);
                                        tmp_msg=tmp_msg+"&#"+x+";";
                                    }
                                    ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+tmp_msg+"</td></tr>";
    				    		//ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td class=\"g3\">"+CBOLbibleActivity.net2_verse[i].txt.replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\n\n","\n").replaceAll("\n", "<br/>")+"</td></tr>";
    				    	   }
    				    		else
    		    				ans=ans+"<tr><td>"+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].cname+"</td><td>"+CBOLbibleActivity.net2_verse[i].txt+"</td></tr>";
    		    				break;
    		    		  }
    		    		
    		        }


			    	ans=ans+"</table></div><div id=\"pb\" style=\"overflow:auto;\"><table border=\"1\">";

				    ans=ans+"<tr><td>"+CBOLbibleActivity.msg_orig+"/ "+CBOLbibleActivity.msg_sn+"/ "+
				    CBOLbibleActivity.msg_orig_orig+"</td><td>"+CBOLbibleActivity.msg_exp+"/"+
				    		CBOLbibleActivity.msg_pro+"/"+CBOLbibleActivity.msg_ana+"/"+CBOLbibleActivity.msg_remark+"</td></tr>";
			    		}
                   // if(1==1) return ans+"</table></div>"+chinesef+" "+chap+"  "+sec+"  "+word+"  "+orig;
				  for (int ii=1;ii<cursor.getCount();ii++)
				  { cursor.moveToNext();
					id=cursor.getInt(0);
				    engs=cursor.getString(1);
				    chap=cursor.getInt(2);
				    sec=cursor.getInt(3);
				    wid=cursor.getInt(4);
				    msg=cursor.getString(5);
				   if (NTOT==1){
						if (msg.equals("+"))
						{
							bgflag=(bgflag+1)%3;
							if (bgflag==0) bgcolor="";
							else if (bgflag==1) bgcolor="bgcolor=\"#ffff99\"";
							else if (bgflag==2) bgcolor="bgcolor=\"#ffcccc\"";
							skip=true;
						}
						
				   }
                  word=msg;

				   if (NTOT==1)
					{
					   word=word.replaceAll("s(\\s)", "\"$1");
					   word=word.replaceAll("s([,.:;}{)])", "\"$1");
					   word=word.replaceAll("s$", "\"");
					}
                      word=to_utf(word);
				   sn=cursor.getString(6).trim();
				    if (sn.length()>0)
				    	sn="<a href=\"javascript:window.web_call.sn('"+sn+"',"+bid+");\">"+sn+"</a>";
				   if (NTOT==1)
				   {
					   pro=bible_tool.de1(cursor.getString(7));
					   wform=bible_tool.de2(cursor.getString(7),cursor.getString(8));
				   }
				   else
				   {
					   pro=cursor.getString(7);
					   wform=bible_tool.heb_par(cursor.getString(8));
				   }
                  orig=cursor.getString(9);
				   //orig="";
				   if (NTOT==1)
				   {
					   orig=orig.replaceAll("s(\\s)", "\"$1");
					   orig=orig.replaceAll("s([,.:;}{)])", "\"$1");
					   orig=orig.replaceAll("s$", "\"");
				   }
				   orig=to_utf(orig);
				   exp=bible_tool.heb_par(bible_tool.gk_par(cursor.getString(10)));
				   remark=bible_tool.heb_par(bible_tool.gk_par(cursor.getString(11)));
				 chinesef=cursor_main.getString(1);
		 			  if (NTOT==2)
		  	    	 	ans=ans+"<tr><td align=\"right\"><div class=\"g2\">"+word+"</div>"+sn+"<div class=\"g2\"><nobr>"+
		  	    	 		orig+"<nobr></div></td><td>"+exp+"<br/>"+
		  	    	 		wform+"/"+remark+"</td></tr>";
		 			  else if (NTOT==1)
		  	     	  {
		  	    	 	if (skip==false)
		  	    	 		ans=ans+"<tr "+bgcolor+"><td><div class=\"g1\">"+word+"</div>"+sn+"<div class=\"g1\">"+
		  			         orig+"</div></td><td>"+exp+"<br/>"+pro+"/"+
		  					wform+"/"+remark+"</td></tr>";
		  	    	 	skip=false;
		  	     	  }
				  }
				   cursor.close();
				   cursor_main.close();
	  	  		}	
	  	  	}//try
	  	  	  catch (SQLiteException ee)
		      {
		    	  ans="";
		    	  CBOLbibleActivity.parsing_local=false;
		    	  if (CBOLbibleActivity.db_parsing!=null && CBOLbibleActivity.db_parsing.isOpen())
		    		  CBOLbibleActivity.db_parsing.close();
			     (new File(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"parsing.db")).delete();
			     (new File(CBOLbibleActivity.LOCAL_DIR+CBOLbibleActivity.DB_PRE+"parsing.zip")).delete();
		      }
        catch (Exception ee){
            return("EEE="+ee.toString()+" "+ee.getStackTrace()[0].getLineNumber());
        }
  	  return ans+"</table></div>&nbsp;&nbsp;<a href=\"javascript:window.web_call.wmemo();\">"+CBOLbibleActivity.msg_memo+"</a>";
    }
    private Thread worker;

    public String comm(String engs,int chap,int sec) 
	 {
    	URL url;
        String content,msg="",ans="";
        URLConnection urlConnection;
        int state=0;
        int pt,pt1;
        int id=-1;
        String title="",com_text="";
        if (CBOLbibleActivity.gurl.data==null)
	    	 return "comm no data";
        try {
            JSONObject pj = new JSONObject(CBOLbibleActivity.gurl.data);
            if (!pj.getString("status").equals("success")) {
                rdic.setText(CBOLbibleActivity.gurl.data);
                return "Query Fail";
            }
            int ji, rec_cnt = pj.getInt("record_count");
            if (rec_cnt<=0) return CBOLbibleActivity.msg_nodata;
            JSONArray reca = pj.getJSONArray("record");
            JSONObject araw;
            JSONObject prevo=pj.getJSONObject("prev");
            JSONObject nexto=pj.getJSONObject("next");
            CBOLbibleActivity.pchap=prevo.getInt("chap");
            CBOLbibleActivity.psec=prevo.getInt("sec");
            CBOLbibleActivity.nchap=nexto.getInt("chap");
            CBOLbibleActivity.nsec=nexto.getInt("sec");
            for (ji=0;ji<rec_cnt;ji++) {
                araw = reca.getJSONObject(ji);
                com_text= araw.getString("com_text");
                title = araw.getString("title");
                ans=ans+""+title+CBOLbibleActivity.msg_comm+":<br/>"+align(com_text);
            }
            return bible_tool.link_ref(ans,engs)+"<br/>&nbsp;&nbsp;<a href=\"javascript:window.web_call.wmemo();\">"+CBOLbibleActivity.msg_memo+"</a>";

          }
      catch(Exception e)
          {
    	  return CBOLbibleActivity.str_nonet+"<a href=\"javascript:window.web_call.set_network();\">"
  				+CBOLbibleActivity.str_enablenet+"</a>"+e;
    	  //+"--"+CBOLbibleActivity.gurl.data;
			//return "<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\"></head><body>此功能需要使用網路，請<a href=\"#\" onclick=\"window.web_call.set_network();\">打開網路連線才能使用</a></body></html>";
          }
	 }
	 static String sntmp="";
	 public String sn(String msg,int pt) 
	 {
		 Cursor cursor ;
		 String ans;
		 int key;
		 String sk="";
		 try{
		 	key=Integer.parseInt(msg);
		 	DecimalFormat df = new DecimalFormat("00000");
			sk=df.format(key);
		}
		catch(Exception e)
		{
		 	key=Integer.parseInt(msg.substring(0,msg.length()-1));
		 	DecimalFormat df = new DecimalFormat("0000");
			sk=df.format(key)+msg.charAt(msg.length()-1);
			
		}
		 if (pt<39) NTOT=2;
		 else NTOT=1;
		 if (NTOT==1)//NT
             cursor = CBOLbibleActivity.db.rawQuery("select txt from gfhl where gsnum='" + sk + "'", null);
		 else//OT
			 cursor = CBOLbibleActivity.db.rawQuery("select txt from hfhl where hsnum='"+sk+"'" , null);
    	 if (cursor.getCount() > 0) 
    	 {
			   
			cursor.moveToFirst();
            ans=cursor.getString(0);
		    cursor.close();
		    /*******/
		    sntmp=msg;
             CBOLbibleActivity.gurl.data =null;
             new Thread() {
                 public void run() {
                     URL url = null;
                     URLConnection urlConnection;
                     String data = null;
                     String burl="";
                     if (NTOT == 1) {
                         burl = "https://bible.fhl.net/json/sbdag.php?gb=" + CBOLbibleActivity.gbcode + "&k=" + sntmp;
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
                         CBOLbibleActivity.gurl.data = data;
                     }
                     else CBOLbibleActivity.gurl.data ="";
                 }
             }.start();

             int cnt=0;
             try {
                 while (CBOLbibleActivity.gurl.data == null && cnt<=500) {
                     Thread.sleep(100);
                     cnt=cnt+100;
                 }
             }
             catch(Exception e){};
		    int rec_cnt=0;
		    if (CBOLbibleActivity.gurl.data!=null && CBOLbibleActivity.gurl.data.length()>0) {
		        try {
                    JSONObject pj = new JSONObject(CBOLbibleActivity.gurl.data);
                    if (!pj.getString("status").equals("success")) {
                        return ans;
                    }
                    rec_cnt = pj.getInt("record_count");
                    if (rec_cnt<=0) return ans;
                    JSONArray reca = pj.getJSONArray("record");
                    JSONObject araw;
                    araw = reca.getJSONObject(0);
                    String outstr=araw.getString("dic_text").replaceAll("<div class=\"idt\">","  ").
                            replaceAll("</div>","").replaceAll("<span class=\"exp\">","  ").
                            replaceAll("</span>","");
                    return ans + "\n============================================\n"+CBOLbibleActivity.msg_cbdag+": "
                            +araw.getString("sn")+"\n"
                            + aligna(outstr);
                }
		        catch (Exception e){return ans;}
            }
		    else return ans;
    	 }
    	 cursor.close();
		 return "";
	 }
    private String aligna(String txt)
    {
        String Seg[]=CBOLbibleActivity.delem;
        String line[]=txt.split("\n");
        int pre_space=0;
        int i,pt,hit=0;
        String msg="";
        String aline="";
        String pad="";
        int em=0;
        boolean flag=true;
        for (i=0;i<line.length;i++)
        {
            if (line[i].trim().length()==0 && flag) continue;
            flag=false;
            hit=-1;
            //line[i]=line[i].replaceAll("\t","    ");
            for (pt=0;pt<Seg.length;pt++)
            {
                hit=line[i].indexOf(Seg[pt]);
                if (hit>=0)
                {
                    em=3;
                    break;
                }
            }
            if (hit>=0)
            {
                //msg=msg+"   "+aline+"";
                for (pt=0;pt<line[i].length();pt++) //去掉一開始的空白
                    if (line[i].charAt(pt)!=' ') break;
                pre_space=pt-1;
                pad="";
                for (pt=0;pt<em;pt++)
                    pad=pad+" ";
                aline=line[i].trim();
            }
            else
                aline=line[i].trim();
            while (aline.length()>25)
            {
                msg=msg+pad+aline.substring(0,25)+"\n";
                aline=aline.substring(25);
            }
            msg=msg+pad+aline+"\n";
        }
        return msg;
    }
	 String search(String keyword,int org,int RG,int bid,int eid,int vid)
	 {
		 Cursor cursor ;
         String msg;
         String query,RANGE;
        String table; 
        String pkeyword;
        int verid;
        if(vid==1)
        	     verid=CBOLbibleActivity.version1;
        else  if (vid==2)  verid=CBOLbibleActivity.version2;
        else verid=0;
        if (keyword.trim().length()==0)
        	   	return "No input!"+" <a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";
        if (keyword.trim().charAt(0)=='#')
        		return bible_tool.proc_ref(keyword, 0);
         if (vid==1&&CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book.equals("ncv"))
             return "This Version Can not Search!"+"<br/><a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";
         if (vid==2&&CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book.equals("ncv"))
             return "This Version Can not Search!"+"<br/><a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";
         pkeyword=keyword.trim().replaceAll("'", "''");
         try
            {
        	 	if (verid<0 && verid>=CBOLbibleActivity.bible_data.length)
        		  verid=0;
        	 	if (org==1)//希臘文 use unv it is better than unv
         		{
        	 		pkeyword="G"+Integer.parseInt(keyword)+">";
        	 		if (RG==0) RG=1;
        	 		table="unv";
         		}
        	 	else if (org==2)
        	 	{ 
        	 		pkeyword="H0"+Integer.parseInt(keyword)+">";
        	 		if (RG==0) RG=2;
        	 		table="unv";
        	 	}
        	 	else
        	 		if (CBOLbibleActivity.bible_data[verid].strong==1)
        	 			table="nstr"+CBOLbibleActivity.bible_data[verid].book;
        	 		else table=CBOLbibleActivity.bible_data[verid].book;
            }
         catch (Exception e) {
				return "Input Error:"+e;
			}
         if (bid!=0||eid!=0)
         	{
        	 	RG=3;
        	 	if (bid==0)
        	 		bid=eid;
        	 	else if (eid==0)
        	 		eid=bid;
        	 	else if (bid>eid)
        	 	{
        	 		int tmp;
        	 		tmp=bid;
        	 		bid=eid;
        	 		eid=tmp;
        	 	}
         	}
         
         if (RG==0)
        	 	RANGE="";
         else if (RG==1)
        	   RANGE= " and main.id>39";
         else if (RG==2)
        	 	RANGE= " and main.id<40";
         else 
        	   RANGE=" and main.id>="+bid+" and main.id<="+eid;
        String qpa[]=pkeyword.split(" ");
        String skey="";
        for  (int i=0;i<qpa.length;i++)
          {
        	  if (qpa[i].trim().length()==0) continue;
        	  skey=skey+" and A.txt like '%"+qpa[i]+"%'";
          }
        	query="select main.engs,A.chap,A.sec,A.txt,main.id,main.chineses from "+table+" as A,main where A.engs=main.engs"+skey+" "+RANGE+" order by A.id asc";
         if (vid==1&&!CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book.equals("unv"))
        	{
        		if (CBOLbibleActivity.db1==null||!CBOLbibleActivity.db1.isOpen())
				 CBOLbibleActivity.db1=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+
						 "bible_"+CBOLbibleActivity.DB_PRE+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book+".db", null);
                cursor = CBOLbibleActivity.db1.rawQuery(query, null);
           }
        else if (vid==2&&!CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book.equals("unv"))
        	{
        		if (CBOLbibleActivity.db2==null||!CBOLbibleActivity.db2.isOpen())
				 CBOLbibleActivity.db2=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+
						 "bible_"+CBOLbibleActivity.DB_PRE+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book+".db", null);
        		cursor = CBOLbibleActivity.db2.rawQuery(query, null);
          }
        else
        		cursor = db.rawQuery(query, null);
         
 	 	if (cursor.getCount() > 400)
 	 		return CBOLbibleActivity.msg_toomany+" <a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";
		if (cursor.getCount() == 0) 
			   return CBOLbibleActivity.msg_nodata1+" <a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";
	   cursor.moveToFirst();
	    int chap;
		int sec;
        String memo_ans=null;
		String engs,ans=null;
         memo_ans=CBOLbibleActivity.msg_total+cursor.getCount()+CBOLbibleActivity.msg_item+"\n";
		msg=CBOLbibleActivity.msg_total+cursor.getCount()+CBOLbibleActivity.msg_item+"<br/>";
		int mark=0,emark=0,snid=0;
		int bak=-3;
		String  KEYCOLOR[]={"#ff0000","#ff33cc","#cc3333","#0000ff","#333399","#004080","#00c4c4","#339900","#ff8000","#bb00c5",
				"#ffff66","#a0ffff","#99ff99","#ff9999"};
			for(int i=0; i<cursor.getCount(); i++) 
			{
			   cursor.moveToPosition(i);
			   bak=cursor.getInt(4);
				while(i<cursor.getCount()&&bak==cursor.getInt(4))		
				{
					cursor.moveToNext();
					i++;
				}
				i--;
				emark=i;
				
				msg=msg+CBOLbibleActivity.booklist[bak-1]+" "+(emark-mark+1)+CBOLbibleActivity.msg_item+"<br/><table border=\"1\">";
				for (i=mark;i<=emark;i++)
				{
					cursor.moveToPosition(i);
					 chap=cursor.getInt(1);
				    sec=cursor.getInt(2);
				    engs=cursor.getString(0).trim();
				    snid=cursor.getInt(4)-1;
				    if (org==0)
				     {
				    	ans=cursor.getString(3);
				    	 for  (int si=0;si<qpa.length;si++)
				          {
				        	  if (qpa[si].trim().length()==0) continue;
				        	  ans=ans.replaceAll(qpa[si],"<strong style=\"background-color:"+KEYCOLOR[si%KEYCOLOR.length]+";\">"+qpa[si]+"</strong>");
				          }
				    	
				     }
				     else if (org==1)
				    	 ans=bible_tool.proc_Strong(cursor.getString(3),snid).replaceAll("&lt;"+Integer.parseInt(keyword)+"&gt;","<strong style=\"background-color:#ffff00;\">&lt;"+Integer.parseInt(keyword)+"&gt;</strong>");
				     else if (org==2)
				    	 ans=bible_tool.proc_Strong(cursor.getString(3),snid).replaceAll("&lt;"+Integer.parseInt(keyword)+"&gt;","<strong style=\"background-color:#ffff00;\">&lt;"+Integer.parseInt(keyword)+"&gt;</strong>");
				      msg=msg+"<tr><td><a href=\"javascript:window.web_call.squery("+(bak-1)+","+chap+","+sec+");\">"+chap+":"+sec+"</a> <a href=\"javascript:window.web_call.par('"+engs+"',"+chap+","+sec+",0);\"><nobr>"
								+CBOLbibleActivity.msg_orig+
										"</a></nobr><br/><nobr><a href=\"javascript:window.web_call.par('"+engs+"',"+chap+","+sec+",1);\">"+CBOLbibleActivity.msg_comm+"</a></nobr></td>";
				    	if (CBOLbibleActivity.bible_data[verid].proc==2)
				    		msg=msg+"<td align=\"right\" class=\"g2\">"+ans+"</td></tr>";
				    	else if (CBOLbibleActivity.bible_data[verid].proc==1)
				    		msg=msg+"<td class=\"g1\">"+ans+"</td></tr>";
				    	else if (CBOLbibleActivity.bible_data[verid].proc==3)
				    		msg=msg+"<td class=\"g3\">"+ans+"</td></tr>";
                        else if (CBOLbibleActivity.bible_data[verid].proc==4)
                            msg=msg+"<td class=\"g4\">"+ans+"</td></tr>";
				    	else
				    		msg=msg+"<td>"+ans+"</td></tr>";	
				      cursor.moveToNext();
				}
				mark=emark+1;
				i=emark;
				msg=msg+"</table>";
			}
			msg=msg+" <a href=\"search.html\"><font size=\"+2\">"+CBOLbibleActivity.msg_search_again+"</font></a>";

			cursor.close();
		   return(msg);
	 }
	 static boolean chkConnectionStatus()
	 {
	   ConnectivityManager conMgr =  (ConnectivityManager)CBOLbibleActivity.now_context.getSystemService(Context.CONNECTIVITY_SERVICE);

	   final NetworkInfo activeNetwork = conMgr.getActiveNetworkInfo();


	   if (activeNetwork != null && activeNetwork.isConnectedOrConnecting()) {
		   return true;
	   } else {
		   return false;
	   } 
	 
	 }

	 
	 
}
