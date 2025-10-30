/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import java.lang.reflect.Type;
/*     */ import java.util.Set;
/*     */ import java.util.function.Function;
/*     */ import javax.inject.Singleton;
/*     */ import javax.ws.rs.core.Context;
/*     */ import org.glassfish.hk2.api.ActiveDescriptor;
/*     */ import org.glassfish.hk2.api.Factory;
/*     */ import org.glassfish.hk2.api.Injectee;
/*     */ import org.glassfish.hk2.api.InjectionResolver;
/*     */ import org.glassfish.hk2.api.ServiceHandle;
/*     */ import org.glassfish.hk2.api.TypeLiteral;
/*     */ import org.glassfish.hk2.utilities.AbstractActiveDescriptor;
/*     */ import org.glassfish.hk2.utilities.InjecteeImpl;
/*     */ import org.glassfish.jersey.internal.inject.ContextInjectionResolver;
/*     */ import org.glassfish.jersey.internal.inject.ForeignRequestScopeBridge;
/*     */ import org.glassfish.jersey.internal.inject.Injectee;
/*     */ import org.glassfish.jersey.internal.inject.InjectionResolver;
/*     */ import org.glassfish.jersey.internal.util.collection.Cache;
/*     */ import org.glassfish.jersey.process.internal.RequestScoped;
/*     */ 
/*     */ @Singleton
/*     */ public class ContextInjectionResolverImpl implements InjectionResolver<Context>, ContextInjectionResolver {
/*     */   @Inject
/*     */   private ServiceLocator serviceLocator;
/*     */   private final Cache<CacheKey, ActiveDescriptor<?>> descriptorCache;
/*     */   private final Cache<CacheKey, Injectee> foreignRequestScopedInjecteeCache;
/*     */   private LazyValue<Set<Class<?>>> foreignRequestScopedComponents;
/*     */   
/*     */   public static final class Binder extends AbstractBinder {
/*     */     protected void configure() {
/*     */       bind(ContextInjectionResolverImpl.class).to(new TypeLiteral<InjectionResolver<Context>>() {
/*     */           
/*     */           }).to(new TypeLiteral<InjectionResolver<Context>>() {
/*     */           
/*     */           }).to(ContextInjectionResolver.class).in(Singleton.class);
/*     */     }
/*     */   }
/*     */   
/*     */   public Object resolve(Injectee injectee, ServiceHandle<?> root) {
/*     */     Injectee newInjectee;
/*     */     Type requiredType = injectee.getRequiredType();
/*     */     boolean isHk2Factory = ReflectionHelper.isSubClassOf(requiredType, Factory.class);
/*     */     if (isHk2Factory) {
/*     */       newInjectee = getFactoryInjectee(injectee, ReflectionHelper.getTypeArgument(requiredType, 0));
/*     */     } else {
/*     */       newInjectee = (Injectee)this.foreignRequestScopedInjecteeCache.apply(new CacheKey(injectee));
/*     */     } 
/*     */     ActiveDescriptor<?> ad = (ActiveDescriptor)this.descriptorCache.apply(new CacheKey(newInjectee));
/*     */     if (ad != null) {
/*     */       ServiceHandle handle = this.serviceLocator.getServiceHandle(ad, newInjectee);
/*     */       if (isHk2Factory)
/*     */         return asFactory(handle); 
/*     */       return handle.getService();
/*     */     } 
/*     */     return null;
/*     */   }
/*     */   
/*     */   public Object resolve(Injectee injectee) {
/*     */     InjecteeImpl hk2injectee = toInjecteeImpl(injectee);
/*     */     return resolve((Injectee)hk2injectee, null);
/*     */   }
/*     */   
/*     */   private static InjecteeImpl toInjecteeImpl(final Injectee injectee) {
/*     */     InjecteeImpl hk2injectee = new InjecteeImpl() {
/*     */         public Class<?> getInjecteeClass() {
/*     */           return injectee.getInjecteeClass();
/*     */         }
/*     */       };
/*     */     hk2injectee.setRequiredType(injectee.getRequiredType());
/*     */     hk2injectee.setRequiredQualifiers(injectee.getRequiredQualifiers());
/*     */     hk2injectee.setParent(injectee.getParent());
/*     */     if (injectee.getInjecteeDescriptor() != null)
/*     */       hk2injectee.setInjecteeDescriptor((ActiveDescriptor)injectee.getInjecteeDescriptor().get()); 
/*     */     return hk2injectee;
/*     */   }
/*     */   
/*  80 */   public ContextInjectionResolverImpl() { this.descriptorCache = new Cache(cacheKey -> this.serviceLocator.getInjecteeDescriptor(cacheKey.injectee));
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
/* 186 */     this.foreignRequestScopedInjecteeCache = new Cache(new Function<CacheKey, Injectee>()
/*     */         {
/*     */           public Injectee apply(ContextInjectionResolverImpl.CacheKey cacheKey) {
/* 189 */             Injectee injectee = cacheKey.getInjectee();
/* 190 */             if (injectee.getParent() != null && 
/* 191 */               Field.class.isAssignableFrom(injectee.getParent().getClass())) {
/* 192 */               Field f = (Field)injectee.getParent();
/* 193 */               if (((Set)ContextInjectionResolverImpl.this.foreignRequestScopedComponents.get()).contains(f.getDeclaringClass())) {
/* 194 */                 Class<?> clazz = f.getType();
/* 195 */                 if (ContextInjectionResolverImpl.this.serviceLocator.getServiceHandle(clazz, new java.lang.annotation.Annotation[0]).getActiveDescriptor().getScopeAnnotation() == RequestScoped.class) {
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */                   
/* 201 */                   AbstractActiveDescriptor<Object> descriptor = BuilderHelper.activeLink(clazz).to(clazz).in(RequestScoped.class).build();
/* 202 */                   return (Injectee)new ContextInjectionResolverImpl.DescriptorOverridingInjectee(injectee, (ActiveDescriptor)descriptor);
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */             
/* 207 */             return injectee;
/*     */           }
/*     */         });
/*     */     
/* 211 */     this.foreignRequestScopedComponents = Values.lazy(this::getForeignRequestScopedComponents); } private Factory asFactory(final ServiceHandle handle) { return new Factory() {
/*     */         public Object provide() { return handle.getService(); }
/*     */         public void dispose(Object instance) {}
/*     */       }; }
/* 215 */   private Set<Class<?>> getForeignRequestScopedComponents() { List<ForeignRequestScopeBridge> scopeBridges = this.serviceLocator.getAllServices(ForeignRequestScopeBridge.class, new java.lang.annotation.Annotation[0]);
/* 216 */     Set<Class<?>> result = new HashSet<>();
/* 217 */     for (ForeignRequestScopeBridge bridge : scopeBridges) {
/* 218 */       Set<Class<?>> requestScopedComponents = bridge.getRequestScopedComponents();
/* 219 */       if (requestScopedComponents != null) {
/* 220 */         result.addAll(requestScopedComponents);
/*     */       }
/*     */     } 
/* 223 */     return result; }
/*     */   private Injectee getFactoryInjectee(Injectee injectee, Type requiredType) { return (Injectee)new RequiredTypeOverridingInjectee(injectee, requiredType); } private static class RequiredTypeOverridingInjectee extends InjecteeImpl {
/*     */     private RequiredTypeOverridingInjectee(Injectee injectee, Type requiredType) { super(injectee);
/*     */       setRequiredType(requiredType); }
/*     */   } private static class DescriptorOverridingInjectee extends InjecteeImpl {
/*     */     private DescriptorOverridingInjectee(Injectee injectee, ActiveDescriptor descriptor) { super(injectee);
/*     */       setInjecteeDescriptor(descriptor); }
/*     */   } public boolean isConstructorParameterIndicator() {
/*     */     return true;
/*     */   } public boolean isMethodParameterIndicator() {
/*     */     return false;
/*     */   } public Class<Context> getAnnotation() {
/*     */     return Context.class;
/*     */   } private static class CacheKey { private final Injectee injectee; private CacheKey(Injectee injectee) {
/* 237 */       this.injectee = injectee;
/*     */       
/* 239 */       this.hash = Objects.hash(new Object[] { injectee.getInjecteeClass(), injectee
/* 240 */             .getInjecteeDescriptor(), injectee
/* 241 */             .getParent(), injectee
/* 242 */             .getRequiredQualifiers(), injectee
/* 243 */             .getRequiredType(), 
/* 244 */             Integer.valueOf(injectee.getPosition()) });
/*     */     }
/*     */     private final int hash;
/*     */     private Injectee getInjectee() {
/* 248 */       return this.injectee;
/*     */     }
/*     */ 
/*     */     
/*     */     public boolean equals(Object o) {
/* 253 */       if (this == o) {
/* 254 */         return true;
/*     */       }
/* 256 */       if (!(o instanceof CacheKey)) {
/* 257 */         return false;
/*     */       }
/* 259 */       CacheKey cacheKey = (CacheKey)o;
/* 260 */       return (this.hash == cacheKey.hash);
/*     */     }
/*     */ 
/*     */     
/*     */     public int hashCode() {
/* 265 */       return this.hash;
/*     */     } }
/*     */ 
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\ContextInjectionResolverImpl.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */