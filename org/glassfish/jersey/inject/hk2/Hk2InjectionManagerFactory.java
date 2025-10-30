/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import jakarta.annotation.Priority;
/*     */ import java.security.AccessController;
/*     */ import org.glassfish.jersey.internal.inject.Bindings;
/*     */ import org.glassfish.jersey.internal.inject.InjectionManager;
/*     */ import org.glassfish.jersey.internal.inject.InjectionManagerFactory;
/*     */ import org.glassfish.jersey.internal.util.PropertiesHelper;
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
/*     */ @Priority(10)
/*     */ public class Hk2InjectionManagerFactory
/*     */   implements InjectionManagerFactory
/*     */ {
/*     */   public static final String HK2_INJECTION_MANAGER_STRATEGY = "org.glassfish.jersey.hk2.injection.manager.strategy";
/*     */   
/*     */   private enum Hk2InjectionManagerStrategy
/*     */   {
/*  52 */     IMMEDIATE
/*     */     {
/*     */       InjectionManager createInjectionManager(Object parent) {
/*  55 */         return new ImmediateHk2InjectionManager(parent);
/*     */       }
/*     */     },
/*     */ 
/*     */ 
/*     */     
/*  61 */     DELAYED
/*     */     {
/*     */       InjectionManager createInjectionManager(Object parent) {
/*  64 */         return new DelayedHk2InjectionManager(parent);
/*     */       }
/*     */     };
/*     */ 
/*     */     
/*     */     abstract InjectionManager createInjectionManager(Object param1Object);
/*     */   }
/*     */   
/*     */   public InjectionManager create(Object parent) {
/*  73 */     return initInjectionManager(getStrategy().createInjectionManager(parent));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean isImmediateStrategy() {
/*  83 */     return (getStrategy() == Hk2InjectionManagerStrategy.IMMEDIATE);
/*     */   }
/*     */   
/*     */   private static Hk2InjectionManagerStrategy getStrategy() {
/*  87 */     String value = AccessController.<String>doPrivileged(PropertiesHelper.getSystemProperty("org.glassfish.jersey.hk2.injection.manager.strategy"));
/*  88 */     if (value == null || value.isEmpty()) {
/*  89 */       return Hk2InjectionManagerStrategy.IMMEDIATE;
/*     */     }
/*     */     
/*  92 */     if ("immediate".equalsIgnoreCase(value))
/*  93 */       return Hk2InjectionManagerStrategy.IMMEDIATE; 
/*  94 */     if ("delayed".equalsIgnoreCase(value)) {
/*  95 */       return Hk2InjectionManagerStrategy.DELAYED;
/*     */     }
/*  97 */     throw new IllegalStateException("Illegal value of org.glassfish.jersey.hk2.injection.manager.strategy. Expected \"immediate\" or \"delayed\", the actual value is: " + value);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private InjectionManager initInjectionManager(InjectionManager injectionManager) {
/* 103 */     injectionManager.register(Bindings.service(injectionManager).to(InjectionManager.class));
/* 104 */     return injectionManager;
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\Hk2InjectionManagerFactory.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */