import java.awt.image.*; import javax.imageio.*; import java.io.*; import java.nio.file.*;
public class BuildRes {
 static BufferedImage rd(File f) throws Exception { BufferedImage i=ImageIO.read(f); BufferedImage o=new BufferedImage(i.getWidth(),i.getHeight(),BufferedImage.TYPE_INT_ARGB); o.getGraphics().drawImage(i,0,0,null); return o; }
 static void wr(BufferedImage i, File f) throws Exception { f.getParentFile().mkdirs(); ImageIO.write(i,"png",f); }
 static void copyTile(BufferedImage s,BufferedImage d,int t){int x=t%16*16,y=t/16*16; for(int a=0;a<16;a++)for(int b=0;b<16;b++)d.setRGB(x+a,y+b,s.getRGB(x+a,y+b));}
 static void sample(BufferedImage s,int x0,int y0,int w,int h,BufferedImage d,int tile){ for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=s.getRGB(x0+(int)((x+0.5)*w/16),y0+(int)((y+0.5)*h/16)); d.setRGB(tile%16*16+x,tile/16*16+y,0xFF000000|(c&0xFFFFFF));}}
 public static void main(String[] a) throws Exception {
  File pe=new File(a[0]), jv=new File(a[1]), out=new File(a[2]);
  // terrain
  BufferedImage t=rd(new File(pe,"terrain.png")), jt=rd(new File(jv,"terrain.png"));
  copyTile(jt,t,52); copyTile(jt,t,53); copyTile(jt,t,98);
  for(int y=0;y<16;y++)for(int x=0;x<16;x++) t.setRGB(175%16*16+x,175/16*16+y,jt.getRGB(12*16+x,y)); // red rose 175 from Java tile 12
  // glowing obsidian at 167 from obsidian (37)
  for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=t.getRGB(37%16*16+x,37/16*16+y); int r=(c>>16)&255,g=(c>>8)&255,b=c&255; float l=(r*0.3f+g*0.59f+b*0.11f)/255f;
   float k=Math.min(1f,l*3.2f); int R=(int)(90+165*k), G=(int)(10+120*k*k), B=(int)(10+20*k);
   t.setRGB(167%16*16+x,167/16*16+y,0xFF000000|R<<16|G<<8|B);}
  // melon 136/137 -> green
  for(int tile: new int[]{136,137}) for(int y=0;y<16;y++)for(int x=0;x<16;x++){int px=tile%16*16+x,py=tile/16*16+y; int c=t.getRGB(px,py); float[] h=java.awt.Color.RGBtoHSB((c>>16)&255,(c>>8)&255,c&255,null);
   float hue=h[0]+0.14f; int rgb=java.awt.Color.HSBtoRGB(hue,Math.min(1f,h[1]*1.1f),h[2]*0.85f); t.setRGB(px,py,(c&0xFF000000)|(rgb&0xFFFFFF));}
  // reactor core active 168 (red glow), depleted 169 (dark)
  for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=t.getRGB(166%16*16+x,166/16*16+y); int r=(c>>16)&255,g=(c>>8)&255,b=c&255; int l=(r*3+g*6+b)/10;
   t.setRGB(168%16*16+x,168/16*16+y,0xFF000000|Math.min(255,l+90)<<16|(l*2/5)<<8|(l/5));
   t.setRGB(169%16*16+x,169/16*16+y,0xFF000000|(l*2/5)<<16|(l*2/5)<<8|(l/2));}
  // emerald ore 173 / block 174 from classic 1.7.10 textures (stone swapped for PE stone); ruby 170/171 = same, recolored red
  File em=new File(jv.getParentFile(),"emerald"); BufferedImage eo=rd(new File(em,"emerald_ore.png")), eb=rd(new File(em,"emerald_block.png"));
  File eos=new File(jv.getParentFile(),"emerald_ore_src.jpg"); boolean custom=eos.exists();
  if(custom){ BufferedImage s=rd(eos); for(int y=0;y<16;y++)for(int x=0;x<16;x++) eo.setRGB(x,y,0xFF000000|(s.getRGB((int)((x+0.5)*s.getWidth()/16),(int)((y+0.5)*s.getHeight()/16))&0xFFFFFF)); }
  for(int y=0;y<16;y++)for(int x=0;x<16;x++){
   int o=eo.getRGB(x,y); float[] ho=java.awt.Color.RGBtoHSB((o>>16)&255,(o>>8)&255,o&255,null);
   int oc= ho[1]<0.2f && !custom ? t.getRGB(1*16+x,y) : o;
   t.setRGB(173%16*16+x,173/16*16+y,oc); t.setRGB(174%16*16+x,174/16*16+y,eb.getRGB(x,y));
   int rc= ho[1]<0.2f ? oc : (0xFF000000|(java.awt.Color.HSBtoRGB(0.985f,Math.min(1f,ho[1]*1.1f),ho[2]*0.95f)&0xFFFFFF));
   t.setRGB(170%16*16+x,170/16*16+y,rc);
   int b=eb.getRGB(x,y); float[] hb=java.awt.Color.RGBtoHSB((b>>16)&255,(b>>8)&255,b&255,null);
   t.setRGB(171%16*16+x,171/16*16+y,0xFF000000|(java.awt.Color.HSBtoRGB(0.985f,Math.min(1f,hb[1]*1.1f),hb[2]*0.95f)&0xFFFFFF));}
  // sky portal base 172 (animated at runtime)
  for(int y=0;y<16;y++)for(int x=0;x<16;x++) t.setRGB(172%16*16+x,172/16*16+y,0xB060A0FF);
  // user-supplied PE textures: idle core 166, active core 168, glowing obsidian 167, depleted 169 = darkened idle
  File rf=jv.getParentFile();
  if(new File(rf,"core_idle.png").exists()){
  BufferedImage ci=rd(new File(rf,"core_idle.png")); int bx0=ci.getWidth(),by0=ci.getHeight(),bx1=0,by1=0;
  for(int y=0;y<ci.getHeight();y++)for(int x=0;x<ci.getWidth();x++){int c=ci.getRGB(x,y); if(((c>>16)&255)<225||((c>>8)&255)<225||(c&255)<225){bx0=Math.min(bx0,x);by0=Math.min(by0,y);bx1=Math.max(bx1,x);by1=Math.max(by1,y);}}
  sample(ci,bx0,by0,bx1-bx0+1,by1-by0+1,t,166);
  }
  if(new File(rf,"core_active.png").exists()){
  BufferedImage ca=rd(new File(rf,"core_active.png")); sample(ca,0,0,ca.getWidth(),ca.getHeight(),t,168);
  }
  if(new File(rf,"glow_obsidian.jpg").exists()){
  BufferedImage go=rd(new File(rf,"glow_obsidian.jpg")); sample(go,0,0,go.getWidth(),go.getHeight(),t,167);
  }
  for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=t.getRGB(166%16*16+x,166/16*16+y); int l=(((c>>16)&255)*3+((c>>8)&255)*6+(c&255))/10; int v=l*2/5;
   t.setRGB(169%16*16+x,169/16*16+y,0xFF000000|v<<16|v<<8|Math.min(255,v+8));}
  wr(t,new File(out,"terrain.png"));
  // icons + hunger
  BufferedImage ic=rd(new File(pe,"gui/icons.png"));
  String[] drum={".....###.","....#MLL#","...#MMML#","...#MMMM#","..#MMMM#.",".#WMMM#..","#WW###...","#WW#.....",".##......"};
  // drumstick sprite and palette from BetaShaderPatcher 1.1.0
  for(int v=0;v<3;v++){ int ox= v==0?16:(v==1?52:61);
   for(int y=0;y<9;y++)for(int x=0;x<9;x++){char ch=drum[y].charAt(x); int col=0;
    if(v==0){ col = ch=='#'?0xFF1E1208:(ch=='.'?0:0xB0302A24); }
    else { if(v==2 && x<4) ch='.';
     switch(ch){case '#':col=0xFF3B1A0B;break;case 'M':col=0xFFB5652B;break;case 'L':col=0xFFE39C5A;break;case 'W':col=0xFFE8E2D0;break;default:col=0;} }
    ic.setRGB(ox+x,27+y,col);} }
  wr(ic,new File(out,"gui/icons.png"));
  // straight copies
  String[][] cp={{"gui/items.png","gui/items.png"},{"gui/gui.png","gui/gui.png"},{"font/default.png","font/default.png"},{"particles.png","particles.png"},{"gui/background.png","gui/background.png"},
   {"gui/title.png","pocket/title.png"},{"gui/touchgui.png","pocket/touchgui.png"},{"gui/gui_blocks.png","pocket/gui_blocks.png"},{"gui/default_world.png","pocket/default_world.png"},
   {"mob/char.png","mob/char.png"},{"mob/chicken.png","mob/chicken.png"},{"mob/cow.png","mob/cow.png"},{"mob/creeper.png","mob/creeper.png"},{"mob/pig.png","mob/pig.png"},{"mob/sheep.png","mob/sheep.png"},{"mob/sheep_fur.png","mob/sheep_fur.png"},{"mob/skeleton.png","mob/skeleton.png"},{"mob/spider.png","mob/spider.png"},{"mob/zombie.png","mob/zombie.png"}};
  for(String[] c:cp){File d=new File(out,c[1]); d.getParentFile().mkdirs(); Files.copy(new File(pe,c[0]).toPath(),d.toPath(),StandardCopyOption.REPLACE_EXISTING);}
  // ruby gem at items (2,12)
  BufferedImage it=rd(new File(out,"gui/items.png"));
  String[] ruby={"................","................","......####......","....##WWLM##....","...#WWLLMMRD#...","..#WLLMRMMMRD#..","..#LLMRMMMMRD#..",".#LLMRMMMMMRDD#.",".#LMMRMMMMMRDD#.",".#MMRRMMMMRRDD#.","..#MRMMMMRRDD#..","..#DRMMMRRDDD#..","...#DRRRRDDD#...","....##DDDD##....","......####......","................"};
  for(int y=0;y<16;y++)for(int x=0;x<16;x++){int col; switch(ruby[y].charAt(x)){case '#':col=0xFF3B0A0E;break;case 'D':col=0xFF8E1620;break;case 'M':col=0xFFD02A36;break;case 'L':col=0xFFEE7680;break;case 'R':col=0xFFA81C28;break;case 'W':col=0xFFF8C8CC;break;default:col=0;} it.setRGB(2*16+x,12*16+y,col);}
  File rs=new File(jv.getParentFile(),"ruby_src.png");
  if(rs.exists()){ BufferedImage r=rd(rs); int cw=r.getWidth()/16, chh=r.getHeight()/16; int bg=r.getRGB(2,2)&0xFFFFFF;
   for(int y=0;y<16;y++)for(int x=0;x<16;x++){int c=r.getRGB(x*cw+cw/2,y*chh+chh/2); int d=Math.abs(((c>>16)&255)-((bg>>16)&255))+Math.abs(((c>>8)&255)-((bg>>8)&255))+Math.abs((c&255)-(bg&255));
    it.setRGB(2*16+x,12*16+y, d<24?0:(0xFF000000|(c&0xFFFFFF)));} }
  BufferedImage ei=rd(new File(new File(jv.getParentFile(),"emerald"),"emerald.png")); for(int y=0;y<16;y++)for(int x=0;x<16;x++) it.setRGB(3*16+x,12*16+y,ei.getRGB(x,y));
  wr(it,new File(out,"gui/items.png"));
  System.out.println("resources built");
 } }
