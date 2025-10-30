/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import javax.inject.Provider;
/*     */ import org.glassfish.hk2.api.Factory;
/*     */ import org.glassfish.jersey.internal.util.collection.Ref;
/*     */ import org.glassfish.jersey.internal.util.collection.Refs;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public abstract class Hk2ReferencingFactory<T>
/*     */   implements Factory<T>
/*     */ {
/*     */   private final Provider<Ref<T>> referenceFactory;
/*     */   
/*     */   private static class EmptyReferenceFactory<T>
/*     */     implements Factory<Ref<T>>
/*     */   {
/*     */     private EmptyReferenceFactory() {}
/*     */     
/*     */     public Ref<T> provide() {
/*  38 */       return Refs.emptyRef();
/*     */     }
/*     */ 
/*     */     
/*     */     public void dispose(Ref<T> instance) {}
/*     */   }
/*     */ 
/*     */   
/*     */   private static class InitializedReferenceFactory<T>
/*     */     implements Factory<Ref<T>>
/*     */   {
/*     */     private final T initialValue;
/*     */     
/*     */     public InitializedReferenceFactory(T initialValue) {
/*  52 */       this.initialValue = initialValue;
/*     */     }
/*     */ 
/*     */     
/*     */     public Ref<T> provide() {
/*  57 */       return Refs.of(this.initialValue);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public void dispose(Ref<T> instance) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public Hk2ReferencingFactory(Provider<Ref<T>> referenceFactory) {
/*  74 */     this.referenceFactory = referenceFactory;
/*     */   }
/*     */ 
/*     */   
/*     */   public T provide() {
/*  79 */     return (T)((Ref)this.referenceFactory.get()).get();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void dispose(T instance) {}
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static <T> Factory<Ref<T>> referenceFactory() {
/*  94 */     return new EmptyReferenceFactory<>();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static <T> Factory<Ref<T>> referenceFactory(T initialValue) {
/* 107 */     if (initialValue == null) {
/* 108 */       return new EmptyReferenceFactory<>();
/*     */     }
/*     */     
/* 111 */     return new InitializedReferenceFactory<>(initialValue);
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\Hk2ReferencingFactory.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */