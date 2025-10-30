/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.annotation.Annotation;
/*     */ import java.lang.reflect.Type;
/*     */ import java.util.Objects;
/*     */ import java.util.Set;
/*     */ import java.util.function.Consumer;
/*     */ import java.util.function.Supplier;
/*     */ import org.glassfish.hk2.api.ActiveDescriptor;
/*     */ import org.glassfish.hk2.api.Descriptor;
/*     */ import org.glassfish.hk2.api.DynamicConfiguration;
/*     */ import org.glassfish.hk2.api.DynamicConfigurationService;
/*     */ import org.glassfish.hk2.api.InjectionResolver;
/*     */ import org.glassfish.hk2.api.PerLookup;
/*     */ import org.glassfish.hk2.api.PerThread;
/*     */ import org.glassfish.hk2.api.ServiceLocator;
/*     */ import org.glassfish.hk2.utilities.AbstractActiveDescriptor;
/*     */ import org.glassfish.hk2.utilities.ActiveDescriptorBuilder;
/*     */ import org.glassfish.hk2.utilities.AliasDescriptor;
/*     */ import org.glassfish.hk2.utilities.Binder;
/*     */ import org.glassfish.hk2.utilities.BuilderHelper;
/*     */ import org.glassfish.hk2.utilities.ServiceLocatorUtilities;
/*     */ import org.glassfish.hk2.utilities.binding.AbstractBinder;
/*     */ import org.glassfish.hk2.utilities.binding.ServiceBindingBuilder;
/*     */ import org.glassfish.hk2.utilities.reflection.ParameterizedTypeImpl;
/*     */ import org.glassfish.jersey.internal.LocalizationMessages;
/*     */ import org.glassfish.jersey.internal.inject.AliasBinding;
/*     */ import org.glassfish.jersey.internal.inject.Binder;
/*     */ import org.glassfish.jersey.internal.inject.Binding;
/*     */ import org.glassfish.jersey.internal.inject.Bindings;
/*     */ import org.glassfish.jersey.internal.inject.ClassBinding;
/*     */ import org.glassfish.jersey.internal.inject.DisposableSupplier;
/*     */ import org.glassfish.jersey.internal.inject.InjectionResolver;
/*     */ import org.glassfish.jersey.internal.inject.InjectionResolverBinding;
/*     */ import org.glassfish.jersey.internal.inject.InstanceBinding;
/*     */ import org.glassfish.jersey.internal.inject.PerLookup;
/*     */ import org.glassfish.jersey.internal.inject.PerThread;
/*     */ import org.glassfish.jersey.internal.inject.SupplierClassBinding;
/*     */ import org.glassfish.jersey.internal.inject.SupplierInstanceBinding;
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
/*     */ class Hk2Helper
/*     */ {
/*     */   static void bind(AbstractHk2InjectionManager injectionManager, Binder jerseyBinder) {
/*  66 */     bind(injectionManager.getServiceLocator(), Bindings.getBindings(injectionManager, jerseyBinder));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   static void bind(ServiceLocator locator, Binding<?, ?> binding) {
/*  76 */     bindBinding(locator, binding);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   static void bind(ServiceLocator locator, Iterable<Binding> descriptors) {
/*  86 */     DynamicConfiguration dc = getDynamicConfiguration(locator);
/*  87 */     for (Binding<?, ?> binding : descriptors) {
/*  88 */       bindBinding(locator, dc, binding);
/*     */     }
/*  90 */     dc.commit();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static DynamicConfiguration getDynamicConfiguration(ServiceLocator locator) {
/* 101 */     DynamicConfigurationService dcs = (DynamicConfigurationService)locator.getService(DynamicConfigurationService.class, new Annotation[0]);
/* 102 */     return dcs.createDynamicConfiguration();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void bindBinding(ServiceLocator locator, Binding<?, ?> binding) {
/* 112 */     DynamicConfiguration dc = getDynamicConfiguration(locator);
/* 113 */     bindBinding(locator, dc, binding);
/* 114 */     dc.commit();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void bindBinding(ServiceLocator locator, DynamicConfiguration dc, Binding<?, ?> binding) {
/* 125 */     if (ClassBinding.class.isAssignableFrom(binding.getClass())) {
/* 126 */       ActiveDescriptor<?> activeDescriptor = translateToActiveDescriptor((ClassBinding)binding);
/* 127 */       bindBinding(locator, dc, activeDescriptor, binding.getAliases());
/*     */     }
/* 129 */     else if (InstanceBinding.class.isAssignableFrom(binding.getClass())) {
/* 130 */       ActiveDescriptor<?> activeDescriptor = translateToActiveDescriptor((InstanceBinding)binding, new Type[0]);
/* 131 */       bindBinding(locator, dc, activeDescriptor, binding.getAliases());
/*     */     }
/* 133 */     else if (InjectionResolverBinding.class.isAssignableFrom(binding.getClass())) {
/* 134 */       InjectionResolverBinding<?> resolverDescriptor = (InjectionResolverBinding)binding;
/* 135 */       bindBinding(locator, dc, wrapInjectionResolver(resolverDescriptor), binding.getAliases());
/* 136 */       bindBinding(locator, dc, translateToActiveDescriptor(resolverDescriptor), binding.getAliases());
/*     */     }
/* 138 */     else if (SupplierClassBinding.class.isAssignableFrom(binding.getClass())) {
/* 139 */       bindSupplierClassBinding(locator, (SupplierClassBinding)binding);
/*     */     }
/* 141 */     else if (SupplierInstanceBinding.class.isAssignableFrom(binding.getClass())) {
/* 142 */       bindSupplierInstanceBinding(locator, (SupplierInstanceBinding)binding);
/*     */     } else {
/*     */       
/* 145 */       throw new RuntimeException(LocalizationMessages.UNKNOWN_DESCRIPTOR_TYPE(binding.getClass().getSimpleName()));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static ActiveDescriptor<?> wrapInjectionResolver(InjectionResolverBinding resolverDescriptor) {
/* 151 */     InjectionResolverWrapper<?> wrappedResolver = new InjectionResolverWrapper(resolverDescriptor.getResolver());
/* 152 */     return translateToActiveDescriptor(Bindings.service(wrappedResolver), new Type[] { (Type)new ParameterizedTypeImpl(InjectionResolver.class, new Type[] { resolverDescriptor
/* 153 */               .getResolver().getAnnotation() }) });
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void bindSupplierInstanceBinding(ServiceLocator locator, SupplierInstanceBinding<?> binding) {
/* 163 */     Consumer<AbstractBinder> bindConsumer = binder -> {
/*     */         Supplier<?> supplier = binding.getSupplier();
/*     */ 
/*     */         
/*     */         boolean disposable = DisposableSupplier.class.isAssignableFrom(supplier.getClass());
/*     */ 
/*     */         
/*     */         AbstractActiveDescriptor<? extends Supplier<?>> supplierBuilder = BuilderHelper.createConstantDescriptor(supplier);
/*     */ 
/*     */         
/*     */         binding.getContracts().forEach(());
/*     */ 
/*     */         
/*     */         supplierBuilder.setName(binding.getName());
/*     */         
/*     */         Objects.requireNonNull(supplierBuilder);
/*     */         
/*     */         binding.getQualifiers().forEach(supplierBuilder::addQualifierAnnotation);
/*     */         
/*     */         binder.bind((Descriptor)supplierBuilder);
/*     */         
/*     */         ServiceBindingBuilder<?> builder = binder.bindFactory(new InstanceSupplierFactoryBridge(supplier, disposable));
/*     */         
/*     */         setupSupplierFactoryBridge((Binding<?, ?>)binding, builder);
/*     */       };
/*     */     
/* 189 */     ServiceLocatorUtilities.bind(locator, new Binder[] { createBinder(bindConsumer) });
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void bindSupplierClassBinding(ServiceLocator locator, SupplierClassBinding<?> binding) {
/* 199 */     Consumer<AbstractBinder> bindConsumer = binder -> {
/*     */         boolean disposable = DisposableSupplier.class.isAssignableFrom(binding.getSupplierClass());
/*     */ 
/*     */         
/*     */         ServiceBindingBuilder<?> supplierBuilder = binder.bind(binding.getSupplierClass());
/*     */ 
/*     */         
/*     */         binding.getContracts().forEach(());
/*     */ 
/*     */         
/*     */         Objects.requireNonNull(supplierBuilder);
/*     */         
/*     */         binding.getQualifiers().forEach(supplierBuilder::qualifiedBy);
/*     */         
/*     */         supplierBuilder.named(binding.getName());
/*     */         
/*     */         supplierBuilder.in(transformScope(binding.getSupplierScope()));
/*     */         
/*     */         binder.bind(supplierBuilder);
/*     */         
/*     */         Type contract = null;
/*     */         
/*     */         if (binding.getContracts().iterator().hasNext()) {
/*     */           contract = binding.getContracts().iterator().next();
/*     */         }
/*     */         
/*     */         ServiceBindingBuilder<?> builder = binder.bindFactory(new SupplierFactoryBridge(locator, contract, binding.getName(), disposable));
/*     */         
/*     */         setupSupplierFactoryBridge((Binding<?, ?>)binding, builder);
/*     */         
/*     */         if (binding.getImplementationType() != null) {
/*     */           builder.asType(binding.getImplementationType());
/*     */         }
/*     */       };
/*     */     
/* 234 */     ServiceLocatorUtilities.bind(locator, new Binder[] { createBinder(bindConsumer) });
/*     */   }
/*     */   
/*     */   private static void setupSupplierFactoryBridge(Binding<?, ?> binding, ServiceBindingBuilder<?> builder) {
/* 238 */     builder.named(binding.getName());
/* 239 */     Objects.requireNonNull(builder); binding.getContracts().forEach(builder::to);
/* 240 */     Objects.requireNonNull(builder); binding.getQualifiers().forEach(builder::qualifiedBy);
/* 241 */     builder.in(transformScope(binding.getScope()));
/*     */     
/* 243 */     if (binding.getRank() != null) {
/* 244 */       builder.ranked(binding.getRank().intValue());
/*     */     }
/*     */     
/* 247 */     if (binding.isProxiable() != null) {
/* 248 */       builder.proxy(binding.isProxiable().booleanValue());
/*     */     }
/*     */     
/* 251 */     if (binding.isProxiedForSameScope() != null) {
/* 252 */       builder.proxyForSameScope(binding.isProxiedForSameScope().booleanValue());
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   static ActiveDescriptor<?> translateToActiveDescriptor(ClassBinding<?> desc) {
/* 258 */     ActiveDescriptorBuilder binding = BuilderHelper.activeLink(desc.getService()).named(desc.getName()).analyzeWith(desc.getAnalyzer());
/*     */     
/* 260 */     if (desc.getScope() != null) {
/* 261 */       binding.in(transformScope(desc.getScope()));
/*     */     }
/*     */     
/* 264 */     if (desc.getRank() != null) {
/* 265 */       binding.ofRank(desc.getRank().intValue());
/*     */     }
/*     */     
/* 268 */     for (Annotation annotation : desc.getQualifiers()) {
/* 269 */       binding.qualifiedBy(annotation);
/*     */     }
/*     */     
/* 272 */     for (Type contract : desc.getContracts()) {
/* 273 */       binding.to(contract);
/*     */     }
/*     */     
/* 276 */     if (desc.isProxiable() != null) {
/* 277 */       binding.proxy(desc.isProxiable().booleanValue());
/*     */     }
/*     */     
/* 280 */     if (desc.isProxiedForSameScope() != null) {
/* 281 */       binding.proxyForSameScope(desc.isProxiedForSameScope().booleanValue());
/*     */     }
/*     */     
/* 284 */     if (desc.getImplementationType() != null) {
/* 285 */       binding.asType(desc.getImplementationType());
/*     */     }
/*     */     
/* 288 */     return (ActiveDescriptor<?>)binding.build();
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
/*     */ 
/*     */   
/*     */   private static void bindBinding(ServiceLocator locator, DynamicConfiguration dc, ActiveDescriptor<?> activeDescriptor, Set<AliasBinding> aliases) {
/* 303 */     ActiveDescriptor<Object> boundDescriptor = dc.bind((Descriptor)activeDescriptor);
/* 304 */     for (AliasBinding alias : aliases) {
/* 305 */       dc.bind((Descriptor)createAlias(locator, boundDescriptor, alias));
/*     */     }
/*     */   }
/*     */   
/*     */   static ActiveDescriptor<?> translateToActiveDescriptor(InstanceBinding<?> desc, Type... contracts) {
/*     */     AbstractActiveDescriptor<?> binding;
/* 311 */     if (contracts.length == 0) {
/* 312 */       binding = BuilderHelper.createConstantDescriptor(desc.getService());
/*     */     } else {
/* 314 */       binding = BuilderHelper.createConstantDescriptor(desc.getService(), null, contracts);
/*     */     } 
/*     */     
/* 317 */     binding.setName(desc.getName());
/* 318 */     binding.setClassAnalysisName(desc.getAnalyzer());
/*     */     
/* 320 */     if (desc.getScope() != null) {
/* 321 */       binding.setScope(desc.getScope().getName());
/*     */     }
/*     */     
/* 324 */     if (desc.getRank() != null) {
/* 325 */       binding.setRanking(desc.getRank().intValue());
/*     */     }
/*     */     
/* 328 */     for (Annotation annotation : desc.getQualifiers()) {
/* 329 */       binding.addQualifierAnnotation(annotation);
/*     */     }
/*     */     
/* 332 */     for (Type contract : desc.getContracts()) {
/* 333 */       binding.addContractType(contract);
/*     */     }
/*     */     
/* 336 */     if (desc.isProxiable() != null) {
/* 337 */       binding.setProxiable(desc.isProxiable());
/*     */     }
/*     */     
/* 340 */     if (desc.isProxiedForSameScope() != null) {
/* 341 */       binding.setProxyForSameScope(desc.isProxiedForSameScope());
/*     */     }
/*     */     
/* 344 */     return (ActiveDescriptor<?>)binding;
/*     */   }
/*     */ 
/*     */   
/*     */   private static ActiveDescriptor<?> translateToActiveDescriptor(InjectionResolverBinding<?> desc) {
/* 349 */     ParameterizedTypeImpl parameterizedType = new ParameterizedTypeImpl(InjectionResolver.class, new Type[] { desc.getResolver().getAnnotation() });
/*     */     
/* 351 */     return (ActiveDescriptor<?>)BuilderHelper.createConstantDescriptor(desc.getResolver(), null, new Type[] { (Type)parameterizedType });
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
/*     */   
/*     */   private static AliasDescriptor<?> createAlias(ServiceLocator locator, ActiveDescriptor<?> descriptor, AliasBinding alias) {
/* 365 */     AliasDescriptor<?> hk2Alias = new AliasDescriptor(locator, descriptor, alias.getContract().getName(), null);
/* 366 */     Objects.requireNonNull(hk2Alias); alias.getQualifiers().forEach(hk2Alias::addQualifierAnnotation);
/* 367 */     Objects.requireNonNull(hk2Alias); alias.getScope().ifPresent(hk2Alias::setScope);
/* 368 */     Objects.requireNonNull(hk2Alias); alias.getRank().ifPresent(hk2Alias::setRanking);
/* 369 */     return hk2Alias;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static Binder createBinder(final Consumer<AbstractBinder> bindConsumer) {
/* 379 */     return (Binder)new AbstractBinder()
/*     */       {
/*     */         protected void configure() {
/* 382 */           bindConsumer.accept(this);
/*     */         }
/*     */       };
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static Class<? extends Annotation> transformScope(Class<? extends Annotation> scope) {
/* 394 */     if (scope == PerLookup.class)
/* 395 */       return (Class)PerLookup.class; 
/* 396 */     if (scope == PerThread.class) {
/* 397 */       return (Class)PerThread.class;
/*     */     }
/* 399 */     return scope;
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\Hk2Helper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */