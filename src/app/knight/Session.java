package app.knight;
final class Session {
 int side,move;
 int[] position,expected;
 String msg;
 boolean ended;
 boolean update(Vision v){
  if(side==0)side=v.side;
  v.orient(side);
  int[] b=v.board;
  if(position==null){
   int[] opening=Chess.start();
   if(Chess.eq(b,opening))position=opening;
   else {
    if(side==1){msg="Начни с новой партии";return false;}
    position=Chess.match(opening,1,b);
    if(position==null){msg="Нужна начальная позиция";return false;}
   }
   if(side==-1&&Chess.eq(position,opening))expected=opening;
  }
  if(expected!=null){
   if(Chess.eq(b,expected)){msg="Жду ход соперника";return false;}
   if(Chess.eq(b,position)){
    msg=move>=4096?"Выбери фигуру вручную":"Жду подтверждение хода";return false;
   }
   int[] result=Chess.match(expected,-side,b);
   if(result==null){msg="Проверяю позицию";return false;}
   position=result;expected=null;move=0;
  }
  if(!Chess.eq(position,b)){msg="Доска изменилась";return false;}
  return true;
 }
 void sent(int m){
  move=m;expected=new int[66];Chess.apply(position,m,expected);
  int[] moves=new int[512],a=new int[66];int n=Chess.moves(expected,-side,moves);
  for(int i=0;i<n;i++){Chess.apply(expected,moves[i],a);if(!Chess.check(a,-side))return;}
  ended=true;
 }
}
