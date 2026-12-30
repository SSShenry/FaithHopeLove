package cbol.CBOLbibleActivity;


import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

class version_data
{
	 String book,cname;
    int proc,strong,ntonly,otonly;
    int downloaded=0;
    boolean can_download=true;
    String nversion,lversion;
    String dpath=null;
}
class verse
{
	 int chap,sec,snid;
	 String txt,engs;
}
public class bible_tool
{
	static String CHINESES[]=CBOLbibleActivity.chineses;
	static String SENGS[]={"Ge","Ex","Le","Nu","De","Jos","Jud","Ru","1Sa","2Sa","1Ki","2Ki","1Ch","2Ch","Ezr","Ne","Es",
			"Job","Ps","Pr","Ec","So","Isa","Jer","La","Eze","Da","Ho","Joe","Am","Ob","Jon","Mic","Na","Hab","Zep",
			"Hag","Zec","Mal","Mt","Mr","Lu","Joh","Ac","Ro","1Co","2Co","Ga","Eph","Php","Col","1Th","2Th","1Ti","2Ti",
			"Tit","Phm","Heb","Jas","1Pe","2Pe","1Jo","2Jo","3Jo","Jude","Re"};
	static String[] ENGS={"Gen","Ex","Lev","Num","Deut","Josh","Judg","Ruth",
    		"1 Sam","2 Sam","1 Kin","2 Kin","1 Chr","2 Chr","Ezra","Neh",
    		"Esth","Job","Ps","Prov","Eccl","Song","Is","Jer","Lam","Ezek",
    		"Dan","Hos","Joel","Amos","Obad","Jon","Mic","Nah","Hab","Zeph",
    		"Hag","Zech","Mal",
    		"Matt","Mark","Luke","John","Acts","Rom","1 Cor","2 Cor","Gal",
    		"Eph","Phil","Col","1 Thess","2 Thess","1 Tim","2 Tim","Titus",
    		"Philem","Heb","James","1 Pet","2 Pet","1 John","2 John","3 John",
    		"Jude","Rev"};
    static String errmsg="";
	public static verse[] parse_net_verse(String txt)
	{

		 int gi=0,state=0,pt=0,pt1=0,vpt=0;
		  String content,msg;
		 verse bible_data[]=null;
		 try
		    {
                JSONObject pj = new JSONObject(txt);
                if (!pj.getString("status").equals("success")) {
                    return null;
                }
                int ji, rec_cnt = pj.getInt("record_count");
                if (rec_cnt<=0) return null;
                JSONArray reca = pj.getJSONArray("record");
                JSONObject araw;
                bible_data=new verse[rec_cnt];
                for (ji=0;ji<rec_cnt;ji++) {
                    araw = reca.getJSONObject(ji);
                    bible_data[ji]=new verse();
                    bible_data[ji].engs=araw.getString("engs");
                    bible_data[ji].chap=araw.getInt("chap");
                    bible_data[ji].sec=araw.getInt("sec");
                    bible_data[ji].txt=araw.getString("bible_text");
                }
		    }
		   catch (Exception e){/*errmsg=e.toString();*/return null;}
		 return bible_data;
	}
	public static version_data[] get_valid_book(String txt)
	{

	    //int gi=0,state=0,pt=0,pt1=0,vpt=0;
	   // String content,msg;
	    version_data bible_data[]=null;
	    try
	    {
			JSONObject pj = new JSONObject(txt);
			if (!pj.getString("status").equals("success")) {
				return null;
			}
			int ji, rec_cnt = pj.getInt("record_count");
			if (rec_cnt<=0) return null;
			CBOLbibleActivity.parsing_version=pj.getString("parsing");
			CBOLbibleActivity.comment_version=pj.getString("comment");
			JSONArray reca = pj.getJSONArray("record");
			JSONObject araw;
			bible_data=new version_data[rec_cnt];
			for (ji=0;ji<rec_cnt;ji++) {
				araw = reca.getJSONObject(ji);
				bible_data[ji]=new version_data();
				bible_data[ji].book=araw.getString("book");
				if (bible_data[ji].book.equals("unv"))
					bible_data[ji].downloaded=1;
				else
					bible_data[ji].downloaded=0;
				bible_data[ji].cname=araw.getString("cname");
				bible_data[ji].proc=araw.getInt("proc");
				bible_data[ji].strong=araw.getInt("strong");
				bible_data[ji].ntonly=araw.getInt("ntonly");
				bible_data[ji].otonly=araw.getInt("otonly");
				if (araw.getInt("candownload")==1)
					bible_data[ji].can_download=true;
				else bible_data[ji].can_download=false;
				bible_data[ji].nversion=araw.getString("version");

			}

	    }
	   catch (Exception e){return null;}
		return bible_data;
	}
	public static String link_ref(String txt1,int ibook_pt)
	{
		try
		{
			int pt,pt1;
			StringBuffer txt=new StringBuffer(txt1);
			txt1=null;
			pt=txt.indexOf("#");
			pt1=txt.indexOf("|");
			while (pt>=0 && pt1>=0 && pt1>pt)
			{
				//txt.replace(pt, pt1+1, "window.web_call.ref('"+txt.substring(pt+1,pt1)+"',"+ibook_pt+""+txt.substring(pt+1,pt1)+"");
				txt.replace(pt, pt1+1, "<a href=\"javascript:window.web_call.ref('"+txt.substring(pt+1,pt1)+"',"+ibook_pt+");\">"+txt.substring(pt+1,pt1)+"</a>");
				pt=txt.indexOf("#");
				pt1=txt.indexOf("|");
			}
			return txt.toString();
		}
		catch (Exception ee){return "";}
	}
	public static String link_ref(String txt,String engs)
	{
		int hit,ii;
		hit=-1;
		for (ii=0;ii<ENGS.length;ii++)
			if (engs.equals(ENGS[ii]))
			{
				hit=ii;
			}
		if (hit<0)
		{
			for (ii=CHINESES.length-1;ii>=0;ii--)
				if (engs.equals(CHINESES[ii]))
				{
					hit=ii;
				}
		}
		if (hit<0)
			return "Can not find:"+engs;
		
		if (txt.length()<=14096)
			return link_ref(txt,hit);
		else
			return txt;
		
	}
	public static String heb_par(String txt)
	{
		
		  String tmp=txt;
		  int pt,pt1;
		  while ((pt=tmp.indexOf("12"))>=0)
		     {
			  
			  		pt1=tmp.indexOf("21");
			  		if (pt1<=pt||pt1<0)
			  			return txt+" decode Error!";
			  		tmp=tmp.substring(0,pt)+"<font class=\"g2\"><nobr>"+tmp.substring(pt+2,pt1).replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("%", "%25")+
			  				"</nobr></font>"+tmp.substring(pt1+2);
		     }

		return tmp;
	}
	public static String gk_par(String txt)
	{
		
		  String tmp=txt;
		  int pt,pt1;
		  while ((pt=tmp.indexOf("<!"))>=0)
		     {
			  
			  		pt1=tmp.indexOf("!>");
			  		if (pt1<=pt||pt1<0)
			  			return txt+" decode Error!";
			  		tmp=tmp.substring(0,pt)+"<font class=\"g1\"><nobr>"+tmp.substring(pt+2,pt1).replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("%", "%25")+
			  				"</nobr></font>"+tmp.substring(pt1+2);
		     }

		return tmp;
	}
	public static String to_utf(String input){
		StringBuilder b = new StringBuilder();
		for (char c : input.toCharArray())
			b.append("\\u").append(String.format("%04X", (int) c));
		return b.toString();
	}
	public static String proc_ref(String txt,int ibook_pt)
	{
		int pt,pt1,proc=0;
		String tok;
		String atok[];
		String sec_str="";
		txt=txt.trim();
		pt=txt.indexOf('#');
		pt1=txt.indexOf('|');
		int book_pt,bchap=0,bsec,echap=0,esec;
		book_pt=ibook_pt;
		int hit;
		int ii;
		String query="";
		if(pt<0)
			pt=-1;
		if (pt1<0)
			pt1=txt.length();
		if (pt1<=pt)
		{
			return "Fail:"+txt;
		}
		tok=txt.substring(pt+1,pt1);
		atok=tok.split(";");
		Cursor cursor ;
		 int chap,sec;
		 
        String msg="<table border=\"0\">";
		for (int i=0;i<atok.length;i++)
		{
				hit=-1;
				atok[i]=atok[i].trim();
				for (ii=CHINESES.length-1;ii>=0;ii--)
					if (atok[i].length()>=CHINESES[ii].length()&&atok[i].substring(0,CHINESES[ii].length()).equals(CHINESES[ii]))
					{
						hit=ii;
						atok[i]=atok[i].substring(CHINESES[ii].length());
					}
				if (hit<0)
				{
					
					for (ii=0;ii<SENGS.length;ii++)
						if (atok[i].length()>=SENGS[ii].length()&&atok[i].substring(0,SENGS[ii].length()).equals(SENGS[ii]))
						{
							hit=ii;
							atok[i]=atok[i].substring(SENGS[ii].length());
						}
				}
				if (hit>=0)
				{
					book_pt=hit;
				}
				try
				{
					query="main.id="+(book_pt+1);
					if ((pt=atok[i].indexOf(':'))>=0) //with chap
					{
						bchap=Integer.parseInt(atok[i].substring(0,pt).trim());
						atok[i]=atok[i].substring(pt+1);
						
						if ((pt=atok[i].indexOf(':'))>=0) //with another chap
						{
							pt1=atok[i].indexOf('-');
							bsec=Integer.parseInt(atok[i].substring(0,pt1).trim());
							query=query+" and A.chap*1000+A.sec>="+(bchap*1000+bsec);
							atok[i]=atok[i].substring(pt1+1);
							pt=atok[i].indexOf(':');
							echap=Integer.parseInt(atok[i].substring(0,pt).trim());
							atok[i]=atok[i].substring(pt+1);
							esec=Integer.parseInt(atok[i].trim());
							query=query+" and A.chap*1000+A.sec<="+(echap*1000+esec);
						}
						else
						{	
							
							if ((pt=atok[i].indexOf('-'))>=0) //with - range
							{
								sec_str="A.sec>="+atok[i].substring(0,pt)+" and A.sec<="+atok[i].substring(pt+1);
							}
							else //only sector
							{
								sec_str="(1=3";
								while((pt=atok[i].indexOf(','))>=0)//with ,
								{
									sec_str=sec_str+" or A.sec="+atok[i].substring(0,pt);
									atok[i]=atok[i].substring(pt+1);
								}
								sec_str=sec_str+" or A.sec="+atok[i]+")";
							}
							query=query+" and A.chap="+bchap+" and "+sec_str;
						}
					}
					else 
					{
						if (atok[i].trim().length()>0)
						{
							bchap=Integer.parseInt(atok[i].trim());
							query=query+" and A.chap="+bchap;
						}
					}		
				}
				catch (Exception ee)
				{
					query="1>3";
				}
				 if (CBOLbibleActivity.version1>=0 && CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].downloaded==1)
				 {
					 if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book.equals("unv"))
						 CBOLbibleActivity.db1=CBOLbibleActivity.db;
	    			 else if (CBOLbibleActivity.db1==null||!CBOLbibleActivity.db1.isOpen())
	    				 CBOLbibleActivity.db1=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+
	    						 "bible_"+CBOLbibleActivity.DB_PRE+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book+".db", null);

			         if (CBOLbibleActivity.stronged==0 && CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].strong==1)
			        	     cursor = CBOLbibleActivity.db1.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from nstr"+
			        	    		 CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book+
			        	    		 " as A,main where A.engs=main.engs and "
			        	         +query+" order by A.id asc", null);
			         else
			     	 		cursor = CBOLbibleActivity.db1.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from "
			     	 				+CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].book+" as A,main where A.engs=main.engs and "+
			     	 				query+" order by A.id asc", null);
			         proc=CBOLbibleActivity.bible_data[CBOLbibleActivity.version1].proc;
				 }
				 else  if (CBOLbibleActivity.version2>=0 && CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].downloaded==1)
				 {
					 if (CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book.equals("unv"))
						 CBOLbibleActivity.db2=CBOLbibleActivity.db;
	    			 else if (CBOLbibleActivity.db2==null||!CBOLbibleActivity.db2.isOpen())
	    				 CBOLbibleActivity.db2=SQLiteDatabase.openOrCreateDatabase(CBOLbibleActivity.LOCAL_DIR+
	    						 "bible_"+CBOLbibleActivity.DB_PRE+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book+".db", null);

			         if (CBOLbibleActivity.stronged==0 && CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].strong==1)
			        	     cursor = CBOLbibleActivity.db2.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from nstr"+
			        	    		 CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book+
			        	    		 " as A,main where A.engs=main.engs and "
			        	         +query+" order by A.id asc", null);
			         else
			     	 		cursor = CBOLbibleActivity.db2.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from "
			     	 				+CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].book+" as A,main where A.engs=main.engs and "+
			     	 				query+" order by A.id asc", null);
			         proc=CBOLbibleActivity.bible_data[CBOLbibleActivity.version2].proc;
				 }
				 else
				 {
					 if (CBOLbibleActivity.stronged==1)
						 cursor = CBOLbibleActivity.db.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from unv as A,main where A.engs=main.engs and "
								 +query+" order by A.id asc", null);
					 else
						 cursor = CBOLbibleActivity.db.rawQuery("select main.chineses,A.chap,A.sec,A.txt,main.id from nstrunv as A,main where A.engs=main.engs and "+query+" order by A.id asc", null);
				 }
		   if (cursor.getCount() > 0) {
			   
			   cursor.moveToFirst();
			try {
				
				for(int iii=0; iii<cursor.getCount(); iii++) 
				{
					chap=cursor.getInt(1);
					sec=cursor.getInt(2);
					book_pt=cursor.getInt(4)-1;								
				msg=msg+"<tr><td>"+cursor.getString(0).trim()+" "+chap+":"+sec+
							"<br/><nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",0);\">"+CBOLbibleActivity.msg_orig+"</a></nobr> "
							+"<nobr><a href=\"javascript:window.web_call.par('"+ENGS[book_pt]+"',"+chap+","+sec+",1);\">"+CBOLbibleActivity.msg_comm+"</a></nobr></td>";	
				String ptmp=cursor.getString(3);
				if (ptmp.equals("a")||ptmp.equals("b")||ptmp.equals("c"))
					ptmp=CBOLbibleActivity.msg_merge_last_sec;
		    	if (proc==2)
		    		msg=msg+"<td align=\"right\" class=\"g2\">"+to_utf(ptmp)+"</td></tr>";
		    	else if (proc==1)
		    		msg=msg+"<td class=\"g1\">"+to_utf(ptmp)+"</td></tr>";
		    	else if (proc==3)
		    		msg=msg+"<td class=\"g3\">"+to_utf(ptmp)+"</td></tr>";
		    	else
		    		msg=msg+"<td>"+to_utf(proc_Strong(ptmp,book_pt))+"</td></tr>";
					cursor.moveToNext();
				}
				
				cursor.close();

			} catch (Exception e) {
				return msg;
			}
		   }		   
		}//token
		msg=msg+"</table>";
		return msg;
	}
	public static String de1(String txt)
    {
		String ans=txt;
		txt=txt.trim();
		for(int i=0;i<CBOLbibleActivity.TPE.length;i++)
		{
			if (CBOLbibleActivity.TPE[i].equals(txt))
			{
				ans=CBOLbibleActivity.TPC[i];
				break;
			}
		}
		return ans;
    }
	public static String de2(String pro,String txt)
    {
		String PC="";
		char now;
		pro=pro.trim();
		txt=txt.trim();
		if (pro.length()==0||txt.length()==0)
			return "";
		if (pro.equals("n")|| pro.charAt(0)=='r'||pro.equals("drp")||pro.equals("crp"))//名詞與代名詞
	    {
			if (txt.length()>0)
			{
				now=txt.charAt(0);
				if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[0];
				else if (now=='g') PC=PC+CBOLbibleActivity.NPMSG[1];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[2];
				else if (now=='a') PC=PC+CBOLbibleActivity.NPMSG[3];
				else if (now=='v') PC=PC+CBOLbibleActivity.NPMSG[4];
				else PC=PC+now;
			}
			if (txt.length()>1)
			{
				now=txt.charAt(1);
				if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[5];
				else if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[6];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[7];
				else PC=PC+now;
			}
			if (txt.length()>2)
			{
				now=txt.charAt(2);
				if (now=='m') PC=PC+CBOLbibleActivity.NPMSG[8];
				else if (now=='f') PC=PC+CBOLbibleActivity.NPMSG[9];
				else if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[10];
				else PC=PC+now;
			}
			if (txt.length()>3)
			{
				now=txt.charAt(3);
				if (now=='1') PC=PC+CBOLbibleActivity.NPMSG[11];
				else if (now=='2') PC=PC+CBOLbibleActivity.NPMSG[12];
				else if (now=='3') PC=PC+CBOLbibleActivity.NPMSG[13];
				else PC=PC+now;
			}
	    }//名詞與代名詞
		if (pro.equals("v")) //動詞
		{
			int ptcp=0; //先假設不是分詞第一人稱
			if (txt.length()>0)
			{
				now=txt.charAt(0);
				if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[14];
				else if (now=='i') PC=PC+CBOLbibleActivity.NPMSG[15];
				else if (now=='f') PC=PC+CBOLbibleActivity.NPMSG[16];
				else if (now=='a') PC=PC+CBOLbibleActivity.NPMSG[17];
				else if (now=='b') PC=PC+CBOLbibleActivity.NPMSG[18];
				else if (now=='e') PC=PC+CBOLbibleActivity.NPMSG[19];
				else if (now=='x') PC=PC+CBOLbibleActivity.NPMSG[20];
				else if (now=='c') PC=PC+CBOLbibleActivity.NPMSG[21];
				else if (now=='y') PC=PC+CBOLbibleActivity.NPMSG[22];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[23];
				else if (now=='g') PC=PC+CBOLbibleActivity.NPMSG[24];
				else PC=PC+now;
			}
			if (txt.length()>1)
			{
				now=txt.charAt(1);
				if (now=='a') PC=PC+CBOLbibleActivity.NPMSG[25];
				else if (now=='m') PC=PC+CBOLbibleActivity.NPMSG[26];
				else if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[27];
				else if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[28];
				else if (now=='o') PC=PC+CBOLbibleActivity.NPMSG[29];
				else PC=PC+now;
			}
			if (txt.length()>2)
			{
				now=txt.charAt(2);
				if (now=='i') PC=PC+CBOLbibleActivity.NPMSG[30];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[31];
				else if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[32];
				else if (now=='o') PC=PC+CBOLbibleActivity.NPMSG[33];
				else if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[34];
				else if (now=='p') 
				{
						PC=PC+CBOLbibleActivity.NPMSG[35];
						if (txt.length()==6)
							ptcp=1;
				}
				else PC=PC+now;
			}
			 if (ptcp==1)
		      {
				 	if (txt.length()>3)
					{
				 		now=txt.charAt(3);
				 		if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[0];
						else if (now=='g') PC=PC+CBOLbibleActivity.NPMSG[1];
						else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[2];
						else if (now=='a') PC=PC+CBOLbibleActivity.NPMSG[3];
						else if (now=='v') PC=PC+CBOLbibleActivity.NPMSG[4];
						else PC=PC+now;
					}
				 	if (txt.length()>4)
					{
				 		now=txt.charAt(4);
				 		if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[5];
						else if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[6];
						else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[7];
						else PC=PC+now;
					}
				 	if (txt.length()>5)
					{
				 		now=txt.charAt(5);
				 		if (now=='m') PC=PC+CBOLbibleActivity.NPMSG[8];
						else if (now=='f') PC=PC+CBOLbibleActivity.NPMSG[9];
						else if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[10];
						else PC=PC+now;
					}   
		      }
		      else  //不是分詞
		      {
		    	  if (txt.length()>3)
					{
				 		now=txt.charAt(3);
				 		if (now=='1') PC=PC+CBOLbibleActivity.NPMSG[11];
						else if (now=='2') PC=PC+CBOLbibleActivity.NPMSG[12];
						else if (now=='3') PC=PC+CBOLbibleActivity.NPMSG[13];
						else PC=PC+now;
					}
		    	  if (txt.length()>4)
					{
				 		now=txt.charAt(4);
				 		if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[5];
						else if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[6];
						else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[7];
						else PC=PC+now;
					}  		    	   
		      }

		}//動詞
		if (pro.equals("a")) //形容詞
		{
			if (txt.length()>0)
			{
				now=txt.charAt(0);
				if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[0];
				else if (now=='g') PC=PC+CBOLbibleActivity.NPMSG[1];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[2];
				else if (now=='a') PC=PC+CBOLbibleActivity.NPMSG[3];
				else if (now=='v') PC=PC+CBOLbibleActivity.NPMSG[4];
				else PC=PC+now;
			}
			if (txt.length()>1)
			{
				now=txt.charAt(1);
				if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[5];
				else if (now=='p') PC=PC+CBOLbibleActivity.NPMSG[6];
				else if (now=='d') PC=PC+CBOLbibleActivity.NPMSG[7];
				else PC=PC+now;
			}
			if (txt.length()>2)
			{
				now=txt.charAt(2);
				if (now=='m') PC=PC+CBOLbibleActivity.NPMSG[8];
				else if (now=='f') PC=PC+CBOLbibleActivity.NPMSG[9];
				else if (now=='n') PC=PC+CBOLbibleActivity.NPMSG[10];
				else PC=PC+now;
			}
			if (txt.length()>3)
			{
				now=txt.charAt(3);
				if (now=='c') PC=PC+CBOLbibleActivity.NPMSG[36];
				else if (now=='s') PC=PC+CBOLbibleActivity.NPMSG[37];
				else PC=PC+now;
			}
		}
		//形容詞OK 

		return PC;
    }
    public static String proc_Strong(String txt,int snid)
    {
    	String msg;
    	StringBuffer buf=new StringBuffer();
    	int pt=0,len=txt.length();
    	int ot=0,sn=0;
    	boolean flag,tflag;
    	try {
			for (int i = 0; i < len; i++) {
				tflag = false;
				if (txt.charAt(i) == '{')//{<WAH >}WAH|WH|WTH|WG|WTG|WAG
				{
					if (i + 5 < len && txt.charAt(i + 1) == '<' && txt.charAt(i + 2) == 'W') {
						i = i + 3;
						if (txt.charAt(i) == 'A' && txt.charAt(i + 1) == 'H') {
							i = i + 2;
							ot = 1;
						} else if (txt.charAt(i) == 'H') {
							i = i + 1;
							ot = 1;
						} else if (txt.charAt(i) == 'T' && txt.charAt(i + 1) == 'H') {
							i = i + 2;
							ot = 1;
							tflag = true;
						} else if (txt.charAt(i) == 'A' && txt.charAt(i + 1) == 'G') {
							i = i + 2;
							ot = 2;
						} else if (txt.charAt(i) == 'T' && txt.charAt(i + 1) == 'G') {
							i = i + 2;
							ot = 2;
							tflag = true;
						} else if (txt.charAt(i) == 'G') {
							i = i + 1;
							ot = 2;
						} else {
							buf.append(txt.substring(i - 3, i));
							continue;
						}
						//search token end
						pt = i;
						flag = false;
						while (pt < len - 1) {
							if (txt.charAt(pt) == '>' && txt.charAt(pt + 1) == '}') {
								flag = true;
								break;
							}
							pt++;
						}
						if (flag) {
							try {
								sn = Integer.parseInt(txt.substring(i, pt));
								if (tflag)
									buf.append("<a href=\"javascript:window.web_call.sn(" + sn + "," + snid + ");\">(" + sn + ")</a> ");
								else
									buf.append("<a href=\"javascript:window.web_call.sn(" + sn + "," + snid + ");\">&lt;" + sn + "&gt;</a> ");
							} catch (Exception ee) {
								if (tflag)
									buf.append("<a href=\"javascript:window.web_call.sn(" + txt.substring(i, pt) + "," + snid + ");\"><font color=\"red\">(" + txt.substring(i, pt) + ")</font></a> ");
								else
									buf.append("<a href=\"javascript:window.web_call.sn(" + txt.substring(i, pt) + "," + snid + ");\"><font color=\"red\">&lt;" + txt.substring(i, pt) + "&gt;</font></a> ");
							}
							i = pt + 1;
							continue;
						} else {
							buf.append(txt.substring(i - 3, i));
							continue;
						}
					} else {
						buf.append(txt.charAt(i));
						continue;
					}
				} else if (txt.charAt(i) == '<') {
					if (i + 4 < len && txt.charAt(i + 1) == 'W') {
						i = i + 2;
						if (txt.charAt(i) == 'A' && txt.charAt(i + 1) == 'H') {
							i = i + 2;
							ot = 1;
						} else if (txt.charAt(i) == 'H') {
							i = i + 1;
							ot = 1;
						} else if (txt.charAt(i) == 'T' && txt.charAt(i + 1) == 'H') {
							i = i + 2;
							ot = 1;
							tflag = true;
						} else if (txt.charAt(i) == 'A' && txt.charAt(i + 1) == 'G') {
							i = i + 2;
							ot = 2;
						} else if (txt.charAt(i) == 'T' && txt.charAt(i + 1) == 'G') {
							i = i + 2;
							ot = 2;
							tflag = true;
						} else if (txt.charAt(i) == 'G') {
							i = i + 1;
							ot = 2;
						} else {
							buf.append(txt.substring(i - 3, i));
							continue;
						}
						//search token end
						pt = i;
						flag = false;
						while (pt < len) {
							if (txt.charAt(pt) == '>') {
								flag = true;
								break;
							}
							pt++;
						}
						if (flag) {
							try {
								sn = Integer.parseInt(txt.substring(i, pt));
								if (tflag)
									buf.append("<a href=\"javascript:window.web_call.sn(" + sn + "," + snid + ");\">(" + sn + ")</a> ");
								else
									buf.append("<a href=\"javascript:window.web_call.sn(" + sn + "," + snid + ");\">&lt;" + sn + "&gt;</a> ");
							} catch (Exception ee) {
								if (tflag)
									buf.append("<a href=\"javascript:window.web_call.sn(" + txt.substring(i, pt) + "," + snid + ");\"><font color=\"red\">(" + txt.substring(i, pt) + ")</font></a> ");
								else
									buf.append("<a href=\"javascript:window.web_call.sn(" + txt.substring(i, pt) + "," + snid + ");\"><font color=\"red\">&lt;" + txt.substring(i, pt) + "&gt;</font></a> ");
							}
							i = pt;
							continue;
						} else {
							buf.append(txt.substring(i - 3, i));
							continue;
						}
					} else {
						buf.append(txt.charAt(i));
						continue;
					}
				} else
					buf.append(txt.charAt(i));
			}
		}
    	catch (Exception e){
    		return txt;
		}
    	return msg=buf.toString();
    }
    public static String proc_html(String txt)
    {
    	String ans="";
    	ans=txt.replaceAll("%","%25");
    	ans=ans.replaceAll("\n","%0C").replaceAll("\r","").replaceAll("\"","\\\\\"").replaceAll("'","%27");
    	
    	return ans;
    }
    public static byte[] EncryptAES(byte[] iv, byte[] key,byte[] text)
    {
        try
        {
            AlgorithmParameterSpec APS = new IvParameterSpec(iv);
            SecretKeySpec SKS = new SecretKeySpec(key, "AES");
            Cipher mC = Cipher.getInstance("AES/CBC/PKCS5Padding");
            mC.init(Cipher.ENCRYPT_MODE,SKS,APS);
            return mC.doFinal(text);
        }
        catch(Exception e)
        {
            return null;
        }
    }

    //iv 16 byte,key 32 byte,text
    public static byte[] DecryptAES(byte[] iv,byte[] key,byte[] text)
    {
        try
        {
            AlgorithmParameterSpec APS = new IvParameterSpec(iv);
            SecretKeySpec SKS = new SecretKeySpec(key, "AES");
            Cipher mC =  Cipher.getInstance("AES/CBC/PKCS5Padding");
            mC.init(Cipher.DECRYPT_MODE,SKS,APS);
            return mC.doFinal(text);
        }
        catch(Exception e)
        {
            byte tmp[]= new byte[0];
            try {
                tmp = e.toString().getBytes("UTF-8");
            } catch (UnsupportedEncodingException e1) {
                e1.printStackTrace();
            }
            return tmp;
        }
    }

}
