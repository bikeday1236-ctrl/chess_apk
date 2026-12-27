package app.knight;
final class Checks {
 static long perft(int[] b,int s,int d){
  if(d==0)return 1;
  int[] m=new int[512],a=new int[66];int n=Chess.moves(b,s,m);long count=0;
  for(int i=0;i<n;i++){Chess.apply(b,m[i],a);if(!Chess.check(a,s))count+=perft(a,-s,d-1);}
  return count;
 }
 static int[] play(int[] b,int p,int q){
  int[] a=new int[66];Chess.apply(b,p+64*q,a);assert Chess.match(b,Integer.signum(b[p]),a)!=null;return a;
 }
 static Vision frame(int[] b,int side){
  Vision v=new Vision();v.board=b.clone();v.side=side;v.orient(side);return v;
 }
 public static void main(String[] args){
  int[] b=Chess.start();
  assert perft(b,1,4)==197281;
  int[] e4=play(b,12,28),e5=play(e4,52,36);
  Session w=new Session();assert w.update(frame(b,1));w.sent(12+64*28);
  assert !w.update(frame(b,1));assert !w.update(frame(e4,1));
  assert w.update(frame(e5,1));assert w.side==1;
  Session black=new Session();assert !black.update(frame(b,-1));assert black.update(frame(e4,-1));
  assert black.side==-1;
  Session quick=new Session();assert quick.update(frame(b,1));quick.sent(12+64*28);assert quick.update(frame(e5,1));
  Session mid=new Session(1);
  assert mid.update(frame(e5,1))&&mid.position[64]==0&&mid.position[65]==-1;
  int[] nf3=play(e5,6,21),nc6=play(nf3,57,42);
  assert new Session(-1).update(frame(nf3,-1));
  mid.sent(6+64*21);
  Vision obscured=frame(nc6,1);obscured.board[60]=99;
  assert !new Session(1).update(obscured);
  assert mid.update(obscured)&&Chess.eq(mid.position,nc6);
  int[] ending=new int[66];ending[1]=6;ending[48]=-6;ending[44]=4;
  assert new Session(1).update(frame(ending,1));
  assert new Session(-1).update(frame(ending,-1));
  Session loop=new Session(1);int[] state=b;
  for(int i=0;i<20;i++){
   assert loop.update(frame(state,1));
   int from=i%2==0?6:21,to=i%2==0?21:6;
   loop.sent(from+64*to);state=play(state,from,to);
   assert !loop.update(frame(state,1));
   state=play(state,63-from,63-to);
  }
  assert loop.update(frame(state,1));
  int[] ep=play(play(play(play(e4,48,40),28,36),51,35),36,43);
  assert ep[35]==0&&ep[43]==1;
  int[] castle=play(play(play(play(play(e5,6,21),57,42),5,26),62,45),4,6);
  assert castle[5]==4&&castle[6]==6&&castle[7]==0;
  int[] mate=play(play(play(b,13,21),52,36),14,30);
  assert new Chess().best(mate,-1)==59+64*31;
  assert new Chess().best(play(mate,59,31),1)==0;
  Vision v=new Vision();v.x=790;v.y=12;v.size=666;
  assert v.px(12,1)==1164&&v.py(12,1)==553&&v.py(28,1)==386;
  assert v.px(51,-1)==1164&&v.py(51,-1)==553;
  assert !v.read(new int[720*1280],1280,720);
  System.out.println("Perft, special moves, mate, both orientations and turn tracking passed");
 }
}
