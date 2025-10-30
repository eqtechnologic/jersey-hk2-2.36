/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.annotation.Annotation;
/*     */ import java.lang.reflect.Type;
/*     */ import java.util.List;
/*     */ import java.util.Objects;
/*     */ import java.util.logging.Level;
/*     */ import java.util.logging.Logger;
/*     */ import java.util.stream.Collectors;
/*     */ import org.glassfish.hk2.api.ActiveDescriptor;
/*     */ import org.glassfish.hk2.api.Descriptor;
/*     */ import org.glassfish.hk2.api.ServiceHandle;
/*     */ import org.glassfish.hk2.api.ServiceLocator;
/*     */ import org.glassfish.hk2.api.ServiceLocatorFactory;
/*     */ import org.glassfish.hk2.utilities.Binder;
/*     */ import org.glassfish.hk2.utilities.ServiceLocatorUtilities;
/*     */ import org.glassfish.jersey.internal.LocalizationMessages;
/*     */ import org.glassfish.jersey.internal.inject.Binding;
/*     */ import org.glassfish.jersey.internal.inject.ClassBinding;
/*     */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
/*     */ import org.glassfish.jersey.internal.inject.InjectionManager;
/*     */ import org.glassfish.jersey.internal.inject.InstanceBinding;
/*     */ import org.glassfish.jersey.internal.inject.ServiceHolder;
/*     */ import org.glassfish.jersey.internal.inject.ServiceHolderImpl;
/*     */ import org.jvnet.hk2.external.runtime.ServiceLocatorRuntimeBean;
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
/*     */ abstract class AbstractHk2InjectionManager
/*     */   implements InjectionManager
/*     */ {
/*  49 */   private static final Logger LOGGER = Logger.getLogger(AbstractHk2InjectionManager.class.getName());
/*     */   
/*  51 */   private static final ServiceLocatorFactory factory = ServiceLocatorFactory.getInstance();
/*     */ 
/*     */ 
/*     */   
/*     */   private ServiceLocator locator;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   AbstractHk2InjectionManager(Object parent) {
/*  61 */     ServiceLocator parentLocator = resolveServiceLocatorParent(parent);
/*  62 */     this.locator = createLocator(parentLocator);
/*     */ 
/*     */     
/*  65 */     ServiceLocatorUtilities.bind(this.locator, new Binder[] { (Binder)new Hk2BootstrapBinder(this.locator) });
/*     */     
/*  67 */     this.locator.setDefaultClassAnalyzerName("JerseyClassAnalyzer");
/*     */ 
/*     */     
/*  70 */     ServiceLocatorRuntimeBean serviceLocatorRuntimeBean = (ServiceLocatorRuntimeBean)this.locator.getService(ServiceLocatorRuntimeBean.class, new Annotation[0]);
/*  71 */     if (serviceLocatorRuntimeBean != null) {
/*  72 */       if (LOGGER.isLoggable(Level.FINE)) {
/*  73 */         LOGGER.fine(LocalizationMessages.HK_2_CLEARING_CACHE(Integer.valueOf(serviceLocatorRuntimeBean.getServiceCacheSize()), 
/*  74 */               Integer.valueOf(serviceLocatorRuntimeBean.getReflectionCacheSize())));
/*     */       }
/*  76 */       serviceLocatorRuntimeBean.clearReflectionCache();
/*  77 */       serviceLocatorRuntimeBean.clearServiceCache();
/*     */     } 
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
/*     */   private static ServiceLocator createLocator(ServiceLocator parentLocator) {
/*  90 */     ServiceLocator result = factory.create(null, parentLocator, null, ServiceLocatorFactory.CreatePolicy.DESTROY);
/*  91 */     result.setNeutralContextClassLoader(false);
/*  92 */     ServiceLocatorUtilities.enablePerThreadScope(result);
/*  93 */     return result;
/*     */   }
/*     */   
/*     */   private static ServiceLocator resolveServiceLocatorParent(Object parent) {
/*  97 */     assertParentLocatorType(parent);
/*     */     
/*  99 */     ServiceLocator parentLocator = null;
/* 100 */     if (parent != null) {
/* 101 */       if (parent instanceof ServiceLocator) {
/* 102 */         parentLocator = (ServiceLocator)parent;
/* 103 */       } else if (parent instanceof AbstractHk2InjectionManager) {
/* 104 */         parentLocator = ((AbstractHk2InjectionManager)parent).getServiceLocator();
/*     */       } 
/*     */     }
/* 107 */     return parentLocator;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void assertParentLocatorType(Object parent) {
/* 116 */     if (parent != null && !(parent instanceof ServiceLocator) && !(parent instanceof AbstractHk2InjectionManager)) {
/* 117 */       throw new IllegalArgumentException(
/* 118 */           LocalizationMessages.HK_2_UNKNOWN_PARENT_INJECTION_MANAGER(parent.getClass().getSimpleName()));
/*     */     }
/*     */   }
/*     */   
/*     */   public ServiceLocator getServiceLocator() {
/* 123 */     return this.locator;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isRegistrable(Class<?> clazz) {
/* 128 */     return Binder.class.isAssignableFrom(clazz);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public <T> List<ServiceHolder<T>> getAllServiceHolders(Class<T> contract, Annotation... qualifiers) {
/* 134 */     return (List<ServiceHolder<T>>)getServiceLocator().getAllServiceHandles(contract, qualifiers).stream()
/* 135 */       .map(sh -> new ServiceHolderImpl(sh.getService(), sh.getActiveDescriptor().getImplementationClass(), sh.getActiveDescriptor().getContractTypes(), sh.getActiveDescriptor().getRanking()))
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 140 */       .collect(Collectors.toList());
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> T getInstance(Class<T> clazz, Annotation... annotations) {
/* 145 */     return (T)getServiceLocator().getService(clazz, annotations);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> T getInstance(Type clazz) {
/* 150 */     return (T)getServiceLocator().getService(clazz, new Annotation[0]);
/*     */   }
/*     */ 
/*     */   
/*     */   public Object getInstance(ForeignDescriptor foreignDescriptor) {
/* 155 */     return getServiceLocator().getServiceHandle((ActiveDescriptor)foreignDescriptor.get()).getService();
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> T getInstance(Class<T> clazz) {
/* 160 */     return (T)getServiceLocator().getService(clazz, new Annotation[0]);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> T getInstance(Class<T> clazz, String classAnalyzer) {
/* 165 */     return (T)getServiceLocator().getService(clazz, classAnalyzer, new Annotation[0]);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> List<T> getAllInstances(Type clazz) {
/* 170 */     return getServiceLocator().getAllServices(clazz, new Annotation[0]);
/*     */   }
/*     */ 
/*     */   
/*     */   public void preDestroy(Object preDestroyMe) {
/* 175 */     getServiceLocator().preDestroy(preDestroyMe);
/*     */   }
/*     */ 
/*     */   
/*     */   public void shutdown() {
/* 180 */     if (factory.find(getServiceLocator().getName()) != null) {
/* 181 */       factory.destroy(getServiceLocator().getName());
/*     */     } else {
/* 183 */       getServiceLocator().shutdown();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public <U> U create(Class<U> clazz) {
/* 189 */     return (U)getServiceLocator().create(clazz);
/*     */   }
/*     */ 
/*     */   
/*     */   public <U> U createAndInitialize(Class<U> clazz) {
/* 194 */     return (U)getServiceLocator().createAndInitialize(clazz);
/*     */   }
/*     */ 
/*     */   
/*     */   public ForeignDescriptor createForeignDescriptor(Binding binding) {
/* 199 */     ForeignDescriptor foreignDescriptor = createAndTranslateForeignDescriptor(binding);
/*     */     
/* 201 */     ActiveDescriptor<Object> activeDescriptor = ServiceLocatorUtilities.addOneDescriptor(getServiceLocator(), (Descriptor)foreignDescriptor.get(), false);
/* 202 */     Objects.requireNonNull(activeDescriptor); return ForeignDescriptor.wrap(activeDescriptor, activeDescriptor::dispose);
/*     */   }
/*     */ 
/*     */   
/*     */   public void inject(Object injectMe) {
/* 207 */     getServiceLocator().inject(injectMe);
/*     */   }
/*     */ 
/*     */   
/*     */   public void inject(Object injectMe, String classAnalyzer) {
/* 212 */     getServiceLocator().inject(injectMe, classAnalyzer);
/*     */   }
/*     */ 
/*     */   
/*     */   private ForeignDescriptor createAndTranslateForeignDescriptor(Binding binding) {
/*     */     ActiveDescriptor<?> activeDescriptor;
/* 218 */     if (ClassBinding.class.isAssignableFrom(binding.getClass())) {
/* 219 */       activeDescriptor = Hk2Helper.translateToActiveDescriptor((ClassBinding)binding);
/* 220 */     } else if (InstanceBinding.class.isAssignableFrom(binding.getClass())) {
/* 221 */       activeDescriptor = Hk2Helper.translateToActiveDescriptor((InstanceBinding)binding, new Type[0]);
/*     */     } else {
/* 223 */       throw new RuntimeException(
/* 224 */           LocalizationMessages.UNKNOWN_DESCRIPTOR_TYPE(binding.getClass().getSimpleName()));
/*     */     } 
/*     */     
/* 227 */     Objects.requireNonNull(activeDescriptor); return ForeignDescriptor.wrap(activeDescriptor, activeDescriptor::dispose);
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\AbstractHk2InjectionManager.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */