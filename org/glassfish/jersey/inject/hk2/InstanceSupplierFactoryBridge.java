/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import java.util.function.Supplier;
/*    */ import org.glassfish.hk2.api.Factory;
/*    */ import org.glassfish.jersey.internal.inject.DisposableSupplier;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class InstanceSupplierFactoryBridge<T>
/*    */   implements Factory<T>
/*    */ {
/*    */   private Supplier<T> supplier;
/*    */   private boolean disposable;
/*    */   
/*    */   InstanceSupplierFactoryBridge(Supplier<T> supplier, boolean disposable) {
/* 47 */     this.supplier = supplier;
/* 48 */     this.disposable = disposable;
/*    */   }
/*    */ 
/*    */   
/*    */   public T provide() {
/* 53 */     return this.supplier.get();
/*    */   }
/*    */ 
/*    */   
/*    */   public void dispose(T instance) {
/* 58 */     if (this.disposable)
/* 59 */       ((DisposableSupplier)this.supplier).dispose(instance); 
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\InstanceSupplierFactoryBridge.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */