/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.annotation.Annotation;
/*     */ import java.lang.reflect.Type;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import javax.inject.Singleton;
/*     */ import org.glassfish.hk2.api.ServiceLocator;
/*     */ import org.glassfish.hk2.utilities.Binder;
/*     */ import org.glassfish.hk2.utilities.ServiceLocatorUtilities;
/*     */ import org.glassfish.jersey.internal.inject.AbstractBinder;
/*     */ import org.glassfish.jersey.internal.inject.Binder;
/*     */ import org.glassfish.jersey.internal.inject.Binding;
/*     */ import org.glassfish.jersey.internal.inject.Bindings;
/*     */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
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
/*     */ public class DelayedHk2InjectionManager
/*     */   extends AbstractHk2InjectionManager
/*     */ {
/*  43 */   private final AbstractBinder bindings = new AbstractBinder()
/*     */     {
/*     */       protected void configure() {}
/*     */     };
/*     */ 
/*     */ 
/*     */   
/*  50 */   private final List<Binder> providers = new ArrayList<>();
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean completed = false;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   DelayedHk2InjectionManager(Object parent) {
/*  60 */     super(parent);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void register(Binding binding) {
/*  69 */     if (this.completed && (binding.getScope() == Singleton.class || binding instanceof org.glassfish.jersey.internal.inject.InstanceBinding)) {
/*  70 */       Hk2Helper.bind(getServiceLocator(), binding);
/*     */     } else {
/*  72 */       this.bindings.bind(binding);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void register(Iterable<Binding> bindings) {
/*  78 */     for (Binding binding : bindings) {
/*  79 */       this.bindings.bind(binding);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void register(Binder binder) {
/*  85 */     for (Binding binding : Bindings.getBindings(this, binder)) {
/*  86 */       this.bindings.bind(binding);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void register(Object provider) throws IllegalArgumentException {
/*  92 */     if (isRegistrable(provider.getClass())) {
/*  93 */       this.providers.add((Binder)provider);
/*  94 */     } else if (Class.class.isInstance(provider) && isRegistrable((Class)provider)) {
/*  95 */       this.providers.add((Binder)createAndInitialize((Class)provider));
/*     */     } else {
/*  97 */       throw new IllegalArgumentException(LocalizationMessages.HK_2_PROVIDER_NOT_REGISTRABLE(provider.getClass()));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void completeRegistration() throws IllegalStateException {
/* 103 */     Hk2Helper.bind(this, (Binder)this.bindings);
/* 104 */     ServiceLocatorUtilities.bind(getServiceLocator(), this.providers.<Binder>toArray(new Binder[0]));
/* 105 */     this.completed = true;
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\DelayedHk2InjectionManager.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */