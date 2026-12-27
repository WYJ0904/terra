package terra;

import static java.lang.Math.*;

/** Pure world-space field. All coordinates are in blocks, including negative quadrants. */
public record Landscape(long seed, boolean wonder) {
    static double smooth(double a,double b,double x) {
        double t=max(0,min(1,(x-a)/(b-a)));
        return t*t*(3-2*t);
    }
    private static long hash(long n) {
        n=(n^(n>>>30))*0xbf58476d1ce4e5b9L;
        n=(n^(n>>>27))*0x94d049bb133111ebL;
        return n^(n>>>31);
    }
    private double lattice(int x,int z,int band) {
        return (hash(seed+341873128712L*x+132897987541L*z+0x632be59bd9b4e019L*band)>>>11)*0x1.0p-52-1;
    }
    private double noise(double x,double z,double scale,int band) {
        double u=(x+.374*z)/scale+.381, v=(z-.374*x)/scale+.612;
        int a=(int)floor(u),b=(int)floor(v);
        double s=smooth(0,1,u-a),t=smooth(0,1,v-b);
        return (1-t)*((1-s)*lattice(a,b,band)+s*lattice(a+1,b,band))
                  +t*((1-s)*lattice(a,b+1,band)+s*lattice(a+1,b+1,band));
    }
    public record Island(int x,int z,double radius,double rz,int y,boolean spring) {}
    public Island island(int cx,int cz) {
        int x=cx*304+152+(int)(43*lattice(cx,cz,32));
        int z=cz*304+152+(int)(42*lattice(cx,cz,33));
        double r=51+26*lattice(cx,cz,34);
        return new Island(x,z,r,r*(.9+.23*lattice(cx,cz,35)),194+(int)(32*lattice(cx,cz,36)),lattice(cx,cz,37)>-.44);
    }
    public record Column(double uplift,double cut,double floor,double ceiling,double low,double high,
                         double snow,double grain,double phase,double cliff) {
        public float apply(int y,float vanilla) {
            if(y<27) return vanilla;
            double d=vanilla;
            // Do not fill low caves under the additional rock mass.
            if(uplift>34 && y>29 && y<uplift+15)
                d=max(d,min(1,min((uplift-y)*.085,(y-30)*.08)));
            if(cut<337 && y>cut-19) {
                double ledge=cliff*(7*sin(y*.134+phase*.65)+3.2*sin(y*.33+phase*.35)+2*grain);
                d=min(d,max(-1,(cut-y+ledge)*.09));
            }
            if(ceiling>floor && y>floor-5 && y<ceiling+5) {
                double rib=2.6*sin(.185*y+phase)+1.3*cos(y*.46+grain);
                d=min(d,max(-1,(max(floor-y,y-ceiling)+rib)*.11));
            }
            if(high>low && y>low-5 && y<high+5)
                d=max(d,min(1,min(high-y,y-low)*.11));
            return (float)d;
        }
    }
    public Column at(int x,int z) {
        double u=x+91*noise(x,z,283,1)+23*noise(x,z,68,2);
        double v=z+83*noise(x,z,302,3)+21*noise(x,z,74,4);
        double plate=noise(u,v,397,5);
        double mass=smooth(-.34,.46,plate);
        double ridge=1-min(1,abs(noise(u,v,162,6))*1.52);
        double folds=1-abs(noise(u,v,57,7));
        double rock=noise(x,z,22,8), grain=noise(x,z,7,9);
        double detail=rock*9+grain*3.6+noise(x,z,3,10)*1.35;
        double relief=54+127*ridge*ridge+35*folds+19*noise(u,v,93,11)+detail;
        double top=min(306,15+mass*(47+relief*(wonder?1.07:1)));
        // A signed drainage field widens into lakes and steepens in the uplands.
        double drainage=abs(260*noise(u,v,238,12)+24*noise(x,z,72,13));
        double lake=smooth(.23,.76,noise(u,v,265,14));
        double width=15+7*noise(u,v,112,15)+66*lake;
        double bank=drainage-width+1.5*grain+3*rock;
        double lip=52-15*lake+2*grain+10*smooth(-11,2,bank);
        double cliff=smooth(-.08,.35,plate+noise(u,v,189,16)*.4);
        double face=smooth(0,99-61*cliff,bank);
        double cut=bank>105?400:lip+face*min(350,78+cliff*180+detail)+160*smooth(36,105,bank);
        double phase=3*noise(x,z,32,17);
        double floor=0, ceiling=0, lo=0,hi=0;
        if(wonder) {
            double hollow=1.0-abs(noise(u,v,193,18))*2.1;
            double pillar=smooth(.48,.78,noise(x,z,31,19));
            double span=52*hollow+detail*.45-56*pillar-9;
            double axis=93+17*noise(u,v,96,20);
            floor=axis-span*.76+grain*3;
            ceiling=axis+span*1.19+rock*7;
            Island a=island(floorDiv(x,304),floorDiv(z,304));
            double dx=(x-a.x)/a.radius,dz=(z-a.z)/a.rz;
            double core=1-sqrt(dx*dx+dz*dz)+.115*rock+.05*grain;
            // The support of the warped ellipse stays inside its cell, even at maximum radius.
            if(core>.025 && lattice(floorDiv(x,304),floorDiv(z,304),39)>-.62) {
                hi=a.y+core*(16+11*noise(x,z,45,21))+.43*detail;
                double buttress=abs(noise(x,z,24,38));
                lo=a.y-sqrt(core)*(14+a.radius*.27+34*buttress)-core*core*12+detail*.78;
            }
        }
        return new Column(top,cut,floor,ceiling,lo,hi,197+21*noise(x,z,68,22)+6*grain,grain,phase,cliff*smooth(68,103,cut));
    }
}
