/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import javax.inject.Singleton;
/*    */ import org.glassfish.hk2.api.ServiceLocator;
/*    */ import org.glassfish.hk2.utilities.Binder;
/*    */ import org.glassfish.hk2.utilities.binding.AbstractBinder;
/*    */ import org.glassfish.jersey.process.internal.RequestScope;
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
/*    */ public class Hk2BootstrapBinder
/*    */   extends AbstractBinder
/*    */ {
/*    */   private final ServiceLocator serviceLocator;
/*    */   
/*    */   Hk2BootstrapBinder(ServiceLocator serviceLocator) {
/* 41 */     this.serviceLocator = serviceLocator;
/*    */   }
/*    */ 
/*    */   
/*    */   protected void configure() {
/* 46 */     install(new Binder[] { (Binder)new JerseyClassAnalyzer.Binder(this.serviceLocator), (Binder)new RequestContext.Binder(), (Binder)new ContextInjectionResolverImpl.Binder(), (Binder)new JerseyErrorService.Binder() });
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
/* 57 */     bind(Hk2RequestScope.class).to(RequestScope.class).in(Singleton.class);
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\Hk2BootstrapBinder.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */