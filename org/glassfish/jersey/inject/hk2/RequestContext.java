/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.annotation.Annotation;
/*     */ import javax.inject.Inject;
/*     */ import javax.inject.Singleton;
/*     */ import org.glassfish.hk2.api.ActiveDescriptor;
/*     */ import org.glassfish.hk2.api.Context;
/*     */ import org.glassfish.hk2.api.ServiceHandle;
/*     */ import org.glassfish.hk2.api.TypeLiteral;
/*     */ import org.glassfish.hk2.utilities.binding.AbstractBinder;
/*     */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
/*     */ import org.glassfish.jersey.process.internal.RequestScope;
/*     */ import org.glassfish.jersey.process.internal.RequestScoped;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ @Singleton
/*     */ public class RequestContext
/*     */   implements Context<RequestScoped>
/*     */ {
/*     */   private final RequestScope requestScope;
/*     */   
/*     */   @Inject
/*     */   public RequestContext(RequestScope requestScope) {
/*  45 */     this.requestScope = requestScope;
/*     */   }
/*     */ 
/*     */   
/*     */   public Class<? extends Annotation> getScope() {
/*  50 */     return (Class)RequestScoped.class;
/*     */   }
/*     */ 
/*     */   
/*     */   public <U> U findOrCreate(ActiveDescriptor<U> activeDescriptor, ServiceHandle<?> root) {
/*  55 */     Hk2RequestScope.Instance instance = (Hk2RequestScope.Instance)this.requestScope.current();
/*     */     
/*  57 */     U retVal = instance.get(ForeignDescriptor.wrap(activeDescriptor));
/*  58 */     if (retVal == null) {
/*  59 */       retVal = (U)activeDescriptor.create(root);
/*  60 */       instance.put(ForeignDescriptor.wrap(activeDescriptor, obj -> activeDescriptor.dispose(obj)), retVal);
/*     */     } 
/*  62 */     return retVal;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean containsKey(ActiveDescriptor<?> descriptor) {
/*  67 */     Hk2RequestScope.Instance instance = (Hk2RequestScope.Instance)this.requestScope.current();
/*  68 */     return instance.contains(ForeignDescriptor.wrap(descriptor));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean supportsNullCreation() {
/*  73 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isActive() {
/*  78 */     return this.requestScope.isActive();
/*     */   }
/*     */ 
/*     */   
/*     */   public void destroyOne(ActiveDescriptor<?> descriptor) {
/*  83 */     Hk2RequestScope.Instance instance = (Hk2RequestScope.Instance)this.requestScope.current();
/*  84 */     instance.remove(ForeignDescriptor.wrap(descriptor));
/*     */   }
/*     */ 
/*     */   
/*     */   public void shutdown() {
/*  89 */     this.requestScope.shutdown();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static class Binder
/*     */     extends AbstractBinder
/*     */   {
/*     */     protected void configure() {
/*  99 */       bindAsContract(RequestContext.class)
/* 100 */         .to((new TypeLiteral<Context<RequestScoped>>() {  }).getType())
/* 101 */         .in(Singleton.class);
/*     */     }
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\RequestContext.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */