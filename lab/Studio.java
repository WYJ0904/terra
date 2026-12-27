package lab;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import terra.*;
public class Studio {
    public static final ThreadLocal<Long> start=new ThreadLocal<>();
    public static final Queue<Long> timing=new ConcurrentLinkedQueue<>();
    static Path file=Path.of("cue"), report=Path.of("studio.log");
    static long next, frameStart, lastFrame, lastCapture;
    static int frames,remaining,shot,rate;
    static String label,prev="",still;
    static boolean ready;
    static double yaw,pan,tilt;
    static final ExecutorService pool=Executors.newSingleThreadExecutor(r->{var t=new Thread(r);t.setDaemon(true);return t;});
    static void log(String s) {
        try{Files.writeString(report,System.currentTimeMillis()+" "+s+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(Exception e){e.printStackTrace();}
    }
    public static void tick(Minecraft m){
        long now=System.currentTimeMillis();
        if(now<next)return;
        next=now+160;
        try{
            String screen=m.gui.screen()==null?"-":m.gui.screen().getClass().getSimpleName();
            if(!prev.equals(screen)){log("screen "+screen);prev=screen;}
            if(m.player!=null && m.getSingleplayerServer()!=null && !ready && screen.equals("-")){
                ready=true;
                if(!m.gui.hud.isHidden())m.gui.hud.toggle();
                var s=m.getSingleplayerServer();
                s.execute(()->{
                    var world=s.overworld();
                    var b=s.getPlayerList().getPlayers().getFirst().blockPosition();
                    log("JOIN seed="+world.getSeed()+" worldSpawn="+s.getRespawnData().pos()+" player="+b+" ground="+world.getBlockState(b.below())+" feet="+world.getBlockState(b)+" head="+world.getBlockState(b.above()));
                });
            }
            if(!Files.isRegularFile(file))return;
            String line=Files.readString(file).strip();
            if(line.isEmpty())return;
            String[] p=line.split(" ");
            if(p[0].equals("new") && (!(m.gui.screen() instanceof TitleScreen)||m.gui.overlay()!=null))return;
            Files.delete(file);
            log("cue "+line);
            switch(p[0]){
                case "new" -> {
                    String name="TerraLab_"+p[1]+"_"+p[2];
                    if(Files.exists(m.gameDirectory.toPath().resolve("saves").resolve(name)))throw new IOException("Existing world");
                    long seed=Long.parseLong(p[2]);
                    var key=ResourceKey.create(Registries.WORLD_PRESET,Identifier.parse("terra_relief:"+p[1]));
                    ready=false;
                    m.options.renderDistance().set(Integer.getInteger("studio.view",12));
                    m.options.simulationDistance().set(5);
                    log("view="+m.options.renderDistance().get()+" sim="+m.options.simulationDistance().get());
                    long salt=new XoroshiroRandomSource(seed).forkPositional().fromHashOf(Terra.FIELD).nextLong();
                    log("salt "+salt);
                    m.createWorldOpenFlows().createFreshLevel(name,new LevelSettings(name,GameType.SURVIVAL,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT),new WorldOptions(seed,true,false),provider->provider.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(key).value().createWorldDimensions(),m.gui.screen());
                }
                case "water" -> {
                    var s=m.getSingleplayerServer();
                    s.execute(()->{
                        var world=s.overworld();
                        int x=Integer.parseInt(p[1]),z=Integer.parseInt(p[2]);
                        for(int j=x-4;j<=x+4;j++){
                            int longest=0,lo=0,hi=0,where=0;
                            for(int k=z-10;k<=z+10;k++){
                                int n=0;
                                for(int y=64;y<270;y++){
                                    if(world.getBlockState(new net.minecraft.core.BlockPos(j,y,k)).is(net.minecraft.world.level.block.Blocks.WATER)) n++;else n=0;
                                    if(n>longest){longest=n;lo=y-n+1;hi=y;where=k;}
                                }
                            }
                            log("water "+j+" "+where+" y="+lo+".."+hi+" n="+longest);
                        }
                    });
                }
                case "quit" -> m.stop();
                case "leave" -> {m.disconnectWithSavingScreen(); m.gui.setScreen(new TitleScreen());ready=false;}
                case "shot" -> still=p[1];
                case "movie" -> { label=p[1];remaining=Integer.parseInt(p[2]);rate=Integer.parseInt(p[3]);yaw=Double.parseDouble(p[4]); pan=Double.parseDouble(p[5]);tilt=Double.parseDouble(p[6]);shot=0;lastCapture=0; }
                case "stats" -> {
                    Long v;var times=new ArrayList<Long>();while((v=timing.poll())!=null)times.add(v);
                    Collections.sort(times);
                    if(!times.isEmpty())log("terrain n="+times.size()+" p50_us="+times.get(times.size()/2)/1000+" p95_us="+times.get(times.size()*95/100)/1000);
                }
                case "cmd" -> {
                    var s=m.getSingleplayerServer();
                    s.execute(()->{for(String command:line.substring(4).split(";"))s.getCommands().performPrefixedCommand(s.createCommandSourceStack(),command);});
                }
            }
        }catch(Exception e){log(e.toString());e.printStackTrace();}
    }
    public static void capture(Minecraft m){
        long now=System.nanoTime();
        if(ready){
            frames++;
            if(now-frameStart>=5_000_000_000L){
                var r=Runtime.getRuntime();
                log(String.format(Locale.ROOT,"fps %.2f mc=%d heapMB=%d xyz=%.1f,%.1f,%.1f yaw=%.1f pitch=%.1f",frames*1e9/(now-frameStart),m.getFps(),(r.totalMemory()-r.freeMemory())/1048576,m.player.getX(),m.player.getY(),m.player.getZ(),m.player.getYRot(),m.player.getXRot()));
                frames=0;frameStart=now;
            }
        } else {frameStart=now;frames=0;}
        String name=still;
        still=null;
        if(remaining>0 && now-lastCapture>=1_000_000_000L/rate){
            lastCapture=now;
            name=label+String.format(Locale.ROOT,"%04d",shot++)+".raw";
            m.player.setYRot((float)(yaw+pan*shot));
            m.player.setXRot((float)tilt);
            if(--remaining==0)log("movie submitted "+label);
        }
        if(name!=null) {
            boolean raw=name.endsWith(".raw"); Path dst=Path.of("frames",raw?name:name+".png");
            Screenshot.takeScreenshot(m.gameRenderer.mainRenderTarget(),im->pool.submit(()->{
                try(im){if(raw){
                    try(var channel=java.nio.channels.FileChannel.open(dst,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
                        var bytes=im.getPixelBytes();
                        while(bytes.hasRemaining())channel.write(bytes);
                    }
                }else im.writeToFile(dst);}catch(Exception ex){log(ex.toString());}
            }));
        }
    }
}
