package app.knight;

final class Chess {
 static final int[] value={0,100,320,334,510,935,20000};
 static final int[] dx={1,0,-1,0,1,1,-1,-1,2,2,-2,-2,1,-1,1,-1};
 static final int[] dy={0,1,0,-1,1,-1,1,-1,1,-1,1,-1,2,2,-2,-2};
 // Files run from a to h, starting at a1. 64 stores castle flags and 65 the en passant square.
 static int[] start(){
  int[] b=new int[66], back={4,2,3,5,6,3,2,4};
  for(int i=0;i<8;i++){b[i]=back[i];b[56+i]=-back[i];b[8+i]=1;b[48+i]=-1;}
  b[64]=15;b[65]=-1;return b;
 }
 static boolean eq(int[] a,int[] b){
  if(a==null||b==null)return false;
  for(int i=0;i<64;i++)if(a[i]!=b[i])return false;
  return true;
 }
 static int step(int p,int d){
  int x=p%8+dx[d], y=p/8+dy[d];return (x|y)>7||x<0||y<0?-1:x+y*8;
 }
 static boolean attack(int[] b,int p,int side){
  for(int d=0;d<16;d++){
   int q=step(p,d);
   if(q<0)continue;
   int t=b[q]*side;
   if(d>=8){if(t==2)return true;continue;}
   if(t==6||t==1&&d>=4&&dy[d]==-side)return true;
   while(t==0){q=step(q,d);if(q<0)break;t=b[q]*side;}
   if(t==5||t==(d<4?4:3))return true;
  }
  return false;
 }
 static boolean check(int[] b,int s){
  for(int i=0;i<64;i++)if(b[i]==s*6)return attack(b,i,-s);return true;
 }
 static int addPawn(int[] m,int n,int p,int q){
  int a=p+q*64;
  if(q<8||q>=56){for(int t=5;t>=2;t--)m[n++]=a+t*4096;}
  else m[n++]=a;
  return n;
 }
 static int moves(int[] b,int s,int[] m){
  int n=0;
  for(int p=0;p<64;p++){
   int t=b[p]*s;
   if(t<=0)continue;
   if(t==1){
    int q=p+s*8;if(q<0||q>63)continue;
    if(b[q]==0){
     n=addPawn(m,n,p,q);
     if(p/8==(s>0?1:6)&&b[q+s*8]==0)m[n++]=p+(q+s*8)*64;
    }
    if(p%8>0&&(b[q-1]*s<0||q-1==b[65]))n=addPawn(m,n,p,q-1);
    if(p%8<7&&(b[q+1]*s<0||q+1==b[65]))n=addPawn(m,n,p,q+1);
    continue;
   }
   int end=t==2?16:t==4?4:8;
   for(int d=t==2?8:t==3?4:0;d<end;d++){
    int q=p;
    while(true){
     q=step(q,d);if(q<0||b[q]*s>0)break;
     m[n++]=p+64*q;
     if(b[q]!=0||t==6||t==2)break;
    }
   }
   if(t==6&&p==(s>0?4:60)&&b[64]!=0&&!attack(b,p,-s)){
    int flags=s>0?b[64]:b[64]>>2;
    if((flags&1)!=0&&b[p+3]==s*4&&b[p+1]==0&&b[p+2]==0&&!attack(b,p+1,-s))m[n++]=p+64*(p+2);
    if((flags&2)!=0&&b[p-4]==s*4&&b[p-1]==0&&b[p-2]==0&&b[p-3]==0&&!attack(b,p-1,-s))m[n++]=p+64*(p-2);
   }
  }
  return n;
 }
 static int rights(int p){return p==0?2:p==7?1:p==56?8:p==63?4:p==4?3:p==60?12:0;}
 static void apply(int[] b,int mv,int[] a){
  System.arraycopy(b,0,a,0,66);
  int p=mv&63,q=mv>>6&63,t=b[p],pr=mv>>12;
  a[p]=0;a[q]=pr==0?t:t>0?pr:-pr;
  a[64]&=~(rights(p)|rights(q));a[65]=-1;
  if(Math.abs(t)==1){
   if(q==b[65])a[q-t*8]=0;
   if(Math.abs(q-p)==16)a[65]=(p+q)/2;
  }
  if(Math.abs(t)==6&&Math.abs(q-p)==2){
   int r=q>p?p+3:p-4;a[(p+q)/2]=b[r];a[r]=0;
  }
 }
 static int[] match(int[] b,int side,int[] after){
  int[] m=new int[512],a=new int[66];int n=moves(b,side,m);
  for(int i=0;i<n;i++){apply(b,m[i],a);if(eq(a,after)&&!check(a,side))return a;}
  return null;
 }
 static int eval(int[] b,int s){
  int score=0,pair=0,enemy=0,material=0;
  for(int i=0;i<64;i++)if(Math.abs(b[i])!=6)material+=value[Math.abs(b[i])];
  for(int p=0;p<64;p++){
   int t=b[p];if(t==0)continue;
   int col=t>0?1:-1, x=p%8,y=t>0?p/8:7-p/8;
   int center=14-Math.abs(x*2-7)-Math.abs(y*2-7);
   t=Math.abs(t);int v=value[t];
   if(t==1){
    v+=y*y*2+center*2;
    if((x==3||x==4)&&y>=3)v+=14;
    if(y<7&&b[p+8*col]==col)v-=18;
   }
   if(t==2)v+=center*5-28;
   if(t==3){v+=center*2;if(col==1)pair++;else enemy++;}
   if(t==4&&y==6)v+=24;
   if(t==5)v+=center;
   if(t==6)v+=material<2450?center*5:(y==0&&(x==6||x==2)?42:0)-center*4;
   score+=v*col;
  }
  return s*(score+(pair>=2?28:0)-(enemy>=2?28:0));
 }
 int[][] boards=matrix(66),list=matrix(512),rank=matrix(512);
 static int[][] matrix(int w){int[][] a=new int[16][];for(int i=0;i<16;i++)a[i]=new int[w];return a;}
 int nodes,root,prefer;
 volatile boolean cancel;
 int search(int side,int depth,int ply,int lo,int hi){
  int[] b=boards[ply],m=list[ply],r=rank[ply],a=boards[ply+1];
  nodes++;
  if(cancel||nodes>95000||ply>=11)return eval(b,side);
  boolean danger=check(b,side),quiet=depth<=0&&!danger;
  if(quiet){
   int v=eval(b,side);
   if(v>=hi)return v;
   if(v>lo)lo=v;
  }
  int n=moves(b,side,m),seen=0;
  for(int i=0;i<n;i++){
   int mv=m[i],q=mv>>6&63,p=mv&63;
   r[i]=(mv==prefer&&ply==0?100000:0)+16*value[Math.abs(b[q])]-value[Math.abs(b[p])]+value[mv>>12]*12;
   if(quiet&&b[q]==0&&mv<4096&&q!=b[65])r[i]=-999999;
  }
  for(int i=0;i<n;i++){
   int j=i;
   for(int k=i+1;k<n;k++)if(r[k]>r[j])j=k;
   if(r[j]==-999999)break;
   int mv=m[j];m[j]=m[i];r[j]=r[i];
   apply(b,mv,a);if(check(a,side))continue;
   seen++;
   int v=-search(-side,depth-1,ply+1,-hi,-lo);
   if(cancel||nodes>95000)return 0;
   if(v>lo){lo=v;if(ply==0)root=mv;}
   if(lo>=hi)break;
  }
  if(seen==0&&!quiet)return danger?-30000+ply:0;
  return lo;
 }
 int best(int[] b,int s){
  if(eq(b,start())&&s==1)return 12+64*28;
  boards[0]=b;nodes=0;prefer=0;
  for(int d=1;d<=5;d++){
   root=0;int v=search(s,d,0,-32000,32000);
   if(cancel||nodes>95000)break;
   prefer=root;if(root==0||v>29000)break;
  }
  return prefer;
 }
 static String name(int i){return ""+(char)('a'+i%8)+(i/8+1);}
}
