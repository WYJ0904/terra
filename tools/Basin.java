import terra.Landscape;
import static java.lang.Math.*;
class Basin {
 public static void main(String[] args){
 var l=new Landscape(Long.parseLong(args[0]),false);
 int n=0;
 for(int z=-960;z<=960;z+=48) for(int x=-960;x<=960;x+=48){
  int water=0,mountains=0;
  for(int a=-80;a<=80;a+=20)for(int b=-60;b<=60;b+=20){
   var c=l.at(x+a,z+b);
   if(c.cut()<61)water++;
  }
  for(int a=-80;a<=80;a+=20){
   var c=l.at(x+a,z-115);
   if(min(c.cut(),c.uplift())>125)mountains++;
  }
  if(water>48&&mountains>=3&&l.at(x,z+70).uplift()<120 && n++<15)System.out.println(x+" "+z+" "+water+" "+mountains);
 }
 }
}
