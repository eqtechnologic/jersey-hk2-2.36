/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import java.lang.reflect.ParameterizedType;
/*    */ import java.lang.reflect.Type;
/*    */ import java.util.Collections;
/*    */ import java.util.IdentityHashMap;
/*    */ import java.util.Map;
/*    */ import java.util.function.Supplier;
/*    */ import org.glassfish.hk2.api.Factory;
/*    */ import org.glassfish.hk2.api.ServiceLocator;
/*    */ import org.glassfish.hk2.utilities.reflection.ParameterizedTypeImpl;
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
/*    */ public class SupplierFactoryBridge<T>
/*    */   implements Factory<T>
/*    */ {
/*    */   private final ServiceLocator locator;
/*    */   private final ParameterizedType beanType;
/*    */   private final String beanName;
/*    */   private final boolean disposable;
/* 54 */   private Map<Object, DisposableSupplier<T>> disposableSuppliers = Collections.synchronizedMap(new IdentityHashMap<>());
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
/*    */   SupplierFactoryBridge(ServiceLocator locator, Type beanType, String beanName, boolean disposable) {
/* 66 */     this.locator = locator;
/* 67 */     this.beanType = (ParameterizedType)new ParameterizedTypeImpl(Supplier.class, new Type[] { beanType });
/* 68 */     this.beanName = beanName;
/* 69 */     this.disposable = disposable;
/*    */   }
/*    */ 
/*    */   
/*    */   public T provide() {
/* 74 */     if (this.beanType != null) {
/* 75 */       Supplier<T> supplier = (Supplier<T>)this.locator.getService(this.beanType, this.beanName, new java.lang.annotation.Annotation[0]);
/* 76 */       T instance = supplier.get();
/* 77 */       if (this.disposable) {
/* 78 */         this.disposableSuppliers.put(instance, (DisposableSupplier<T>)supplier);
/*    */       }
/* 80 */       return instance;
/*    */     } 
/* 82 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void dispose(T instance) {
/* 88 */     if (this.disposable) {
/* 89 */       DisposableSupplier<T> disposableSupplier = this.disposableSuppliers.remove(instance);
/* 90 */       disposableSupplier.dispose(instance);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\SupplierFactoryBridge.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */