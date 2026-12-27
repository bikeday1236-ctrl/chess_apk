package app.knight;
final class Session {
 int side,move;
 int[] position,expected;
 String msg;
 boolean ended;
 Session(){}
 Session(int color){side=color;}
 // Unknown squares may obscure stationary pieces, never the move itself.
 static boolean agrees(int[] seen,int[] known){
  if(known==null)return false;
  int hidden=0;
  for(int i=0;i<64;i++){
   if(seen[i]==99){if(++hidden>2)return false;}
   else if(seen[i]!=known[i])return false;
  }
  return true;
 }
 static int[] reply(int[] prior,int s,int[] seen){
  int[] moves=new int[512],next=new int[66],found=null;
  int n=Chess.moves(prior,s,moves);
  for(int i=0;i<n;i++){
   int m=moves[i];if(seen[m&63]==99||seen[m>>6&63]==99)continue;
   Chess.apply(prior,m,next);
   if(!agrees(seen,next)||Chess.check(next,s))continue;
   if(found!=null)return null;
   found=next.clone();
  }
  return found;
 }
 boolean update(Vision v){
  if(side==0)side=v.side;
  v.orient(side);
  int[] b=v.board;
  if(position==null){
   if(!Vision.complete(b)){msg="Уточняю фигуры";return false;}
   int[] opening=Chess.start();
   if(Chess.eq(b,opening)){
    position=opening;if(side==-1)expected=opening;
   }else{
    if(Chess.check(b,-side)){msg="Сейчас ход соперника";return false;}
    if(side==-1)position=Chess.match(opening,1,b);
    if(position==null){
     position=b.clone();
     // A still image cannot establish earlier castle or en passant rights.
     position[64]=0;position[65]=-1;
    }
   }
  }
  if(expected!=null){
   if(agrees(b,expected)){msg="Жду ход соперника";return false;}
   if(agrees(b,position)){
    msg=move>=4096?"Выбери фигуру вручную":"Жду подтверждение хода";return false;
   }
   int[] result=reply(expected,-side,b);
   if(result==null){msg="Проверяю позицию";return false;}
   position=result;expected=null;move=0;
  }
  if(!agrees(b,position)){msg="Доска изменилась";return false;}
  return true;
 }
 void sent(int m){
  move=m;expected=new int[66];Chess.apply(position,m,expected);
  int[] moves=new int[512],a=new int[66];int n=Chess.moves(expected,-side,moves);
  for(int i=0;i<n;i++){Chess.apply(expected,moves[i],a);if(!Chess.check(a,-side))return;}
  ended=true;
 }
}
