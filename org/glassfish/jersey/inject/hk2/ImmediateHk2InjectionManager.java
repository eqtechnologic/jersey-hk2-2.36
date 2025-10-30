/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import java.lang.annotation.Annotation;
/*    */ import java.lang.reflect.Type;
/*    */ import java.util.List;
/*    */ import org.glassfish.hk2.api.ServiceLocator;
/*    */ import org.glassfish.hk2.utilities.Binder;
/*    */ import org.glassfish.hk2.utilities.ServiceLocatorUtilities;
/*    */ import org.glassfish.jersey.internal.inject.Binder;
/*    */ import org.glassfish.jersey.internal.inject.Binding;
/*    */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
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
/*    */ public class ImmediateHk2InjectionManager
/*    */   extends AbstractHk2InjectionManager
/*    */ {
/*    */   ImmediateHk2InjectionManager(Object parent) {
/* 38 */     super(parent);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void completeRegistration() throws IllegalStateException {}
/*    */ 
/*    */ 
/*    */   
/*    */   public void register(Binding binding) {
/* 48 */     Hk2Helper.bind(getServiceLocator(), binding);
/*    */   }
/*    */ 
/*    */   
/*    */   public void register(Iterable<Binding> descriptors) {
/* 53 */     Hk2Helper.bind(getServiceLocator(), descriptors);
/*    */   }
/*    */ 
/*    */   
/*    */   public void register(Binder binder) {
/* 58 */     Hk2Helper.bind(this, binder);
/*    */   }
/*    */ 
/*    */   
/*    */   public void register(Object provider) {
/* 63 */     if (isRegistrable(provider.getClass())) {
/* 64 */       ServiceLocatorUtilities.bind(getServiceLocator(), new Binder[] { (Binder)provider });
/* 65 */     } else if (Class.class.isInstance(provider) && isRegistrable((Class)provider)) {
/* 66 */       ServiceLocatorUtilities.bind(getServiceLocator(), new Binder[] { (Binder)
/* 67 */             createAndInitialize((Class)provider) });
/*    */     } else {
/* 69 */       throw new IllegalArgumentException(LocalizationMessages.HK_2_PROVIDER_NOT_REGISTRABLE(provider.getClass()));
/*    */     } 
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\ImmediateHk2InjectionManager.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */