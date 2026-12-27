import terra.Landscape;
import static java.lang.Math.*;
public class Scout {
    static Landscape l;
    static double h(int x,int z){
        var c=l.at(x,z);
        return max(62,min(c.uplift(),c.cut()));
    }
    public static void main(String[] args){
        l=new Landscape(Long.parseLong(args[0]),true);
        if(args.length>1){
            int x0=Integer.parseInt(args[1]),z0=Integer.parseInt(args[2]),step=Integer.parseInt(args[3]);
            for(int z=z0-12*step;z<=z0+12*step;z+=step){
                System.out.printf("%5d ",z);
                for(int x=x0-15*step;x<=x0+15*step;x+=step){
                    var c=l.at(x,z);
                    if(args.length==4)System.out.print(c.high()>0?" @":" .:o+uX%#W".substring((int)((h(x,z)-62)/26),(int)((h(x,z)-62)/26)+1)+" ");
                    else System.out.printf("%3d ",(int)(args[4].equals("f")?c.floor():args[4].equals("c")?c.ceiling():h(x,z)));
                }System.out.println();
            }return;
        }
        for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++){
            var a=l.island(i,j);
            int x=a.x(),z=a.z();
            if(l.at(x,z).high()>0 && a.spring() && a.radius()>50 && h(x,z)<100 && h(x,z+100)<100 && h(x,z+50)<95){
                int e=z+(int)(a.rz()*.64);
                while(l.at(x,e).high()>0)e++;
                System.out.printf("sky %d %d y%d r%d edge%d\n",x,z,a.y(),(int)a.radius(),e);
            }
        }
        int peaks=0,caves=0,gorges=0;
        for(int z=-800;z<=800;z+=12)for(int x=-800;x<=800;x+=12){
            var c=l.at(x,z);
            if(h(x,z)>255 && h(x,z+108)<114 && h(x,z+64)<175 && peaks++<9) System.out.printf("peak %d %d h%d\n",x,z,(int)h(x,z));
            if(c.cut()<59 && h(x-40,z)>148 && h(x+40,z)>148 && h(x,z+50)<93 && gorges++<9)System.out.printf("gorge %d %d\n",x,z);
            if(c.ceiling()-c.floor()>59 && h(x,z)>c.ceiling()+15 && h(x,z+64)<75 && h(x,z-48)>160 && caves++<12)System.out.printf("cave %d %d f%d c%d\n",x,z,(int)c.floor(),(int)c.ceiling());
        }
    }
}
