/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.lang.annotation.Annotation;
/*     */ import java.lang.reflect.Constructor;
/*     */ import java.lang.reflect.Field;
/*     */ import java.lang.reflect.Method;
/*     */ import java.lang.reflect.Modifier;
/*     */ import java.security.AccessController;
/*     */ import java.util.List;
/*     */ import java.util.Objects;
/*     */ import java.util.Set;
/*     */ import java.util.function.Supplier;
/*     */ import javax.inject.Inject;
/*     */ import javax.inject.Named;
/*     */ import javax.inject.Singleton;
/*     */ import org.glassfish.hk2.api.ClassAnalyzer;
/*     */ import org.glassfish.hk2.api.MultiException;
/*     */ import org.glassfish.hk2.api.ServiceLocator;
/*     */ import org.glassfish.hk2.utilities.binding.AbstractBinder;
/*     */ import org.glassfish.jersey.internal.Errors;
/*     */ import org.glassfish.jersey.internal.LocalizationMessages;
/*     */ import org.glassfish.jersey.internal.inject.InjectionResolver;
/*     */ import org.glassfish.jersey.internal.util.collection.ImmutableCollectors;
/*     */ import org.glassfish.jersey.internal.util.collection.LazyValue;
/*     */ import org.glassfish.jersey.internal.util.collection.Value;
/*     */ import org.glassfish.jersey.internal.util.collection.Values;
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
/*     */ @Singleton
/*     */ @Named("JerseyClassAnalyzer")
/*     */ public final class JerseyClassAnalyzer
/*     */   implements ClassAnalyzer
/*     */ {
/*     */   public static final String NAME = "JerseyClassAnalyzer";
/*     */   private final ClassAnalyzer defaultAnalyzer;
/*     */   private final LazyValue<Set<Class>> resolverAnnotations;
/*     */   
/*     */   public static final class Binder
/*     */     extends AbstractBinder
/*     */   {
/*     */     private final ServiceLocator serviceLocator;
/*     */     
/*     */     public Binder(ServiceLocator serviceLocator) {
/*  77 */       this.serviceLocator = serviceLocator;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     protected void configure() {
/*  83 */       ClassAnalyzer defaultAnalyzer = (ClassAnalyzer)this.serviceLocator.getService(ClassAnalyzer.class, "default", new Annotation[0]);
/*     */       
/*  85 */       Supplier<List<InjectionResolver>> resolvers = () -> this.serviceLocator.getAllServices(InjectionResolver.class, new Annotation[0]);
/*     */       
/*  87 */       bind(new JerseyClassAnalyzer(defaultAnalyzer, resolvers))
/*  88 */         .analyzeWith("default")
/*  89 */         .named("JerseyClassAnalyzer")
/*  90 */         .to(ClassAnalyzer.class);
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
/*     */   private JerseyClassAnalyzer(ClassAnalyzer defaultAnalyzer, Supplier<List<InjectionResolver>> supplierResolvers) {
/* 103 */     this.defaultAnalyzer = defaultAnalyzer;
/* 104 */     Value<Set<Class>> resolvers = () -> (Set)((List)supplierResolvers.get()).stream().filter(InjectionResolver::isConstructorParameterIndicator).map(InjectionResolver::getAnnotation).collect(ImmutableCollectors.toImmutableSet());
/*     */ 
/*     */ 
/*     */     
/* 108 */     this.resolverAnnotations = Values.lazy(resolvers);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public <T> Constructor<T> getConstructor(Class<T> clazz) throws MultiException, NoSuchMethodException {
/* 114 */     if (clazz.isLocalClass()) {
/* 115 */       throw new NoSuchMethodException(LocalizationMessages.INJECTION_ERROR_LOCAL_CLASS_NOT_SUPPORTED(clazz.getName()));
/*     */     }
/* 117 */     if (clazz.isMemberClass() && !Modifier.isStatic(clazz.getModifiers())) {
/* 118 */       throw new NoSuchMethodException(
/* 119 */           LocalizationMessages.INJECTION_ERROR_NONSTATIC_MEMBER_CLASS_NOT_SUPPORTED(clazz.getName()));
/*     */     }
/*     */ 
/*     */     
/*     */     try {
/* 124 */       Constructor<T> retVal = this.defaultAnalyzer.getConstructor(clazz);
/*     */       
/* 126 */       Class<?>[] args = retVal.getParameterTypes();
/* 127 */       if (args.length != 0) {
/* 128 */         return retVal;
/*     */       }
/*     */ 
/*     */       
/* 132 */       Inject i = retVal.<Inject>getAnnotation(Inject.class);
/* 133 */       if (i != null) {
/* 134 */         return retVal;
/*     */       
/*     */       }
/*     */     }
/* 138 */     catch (NoSuchMethodException noSuchMethodException) {
/*     */     
/* 140 */     } catch (MultiException me) {
/* 141 */       if (me.getErrors().size() != 1 && !(me.getErrors().get(0) instanceof IllegalArgumentException)) {
/* 142 */         throw me;
/*     */       }
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 149 */     Objects.requireNonNull(clazz); Constructor[] arrayOfConstructor = AccessController.<Constructor[]>doPrivileged(clazz::getDeclaredConstructors);
/* 150 */     Constructor<?> selected = null;
/* 151 */     int selectedSize = 0;
/* 152 */     int maxParams = -1;
/*     */     
/* 154 */     for (Constructor<?> constructor : arrayOfConstructor) {
/* 155 */       Class<?>[] params = constructor.getParameterTypes();
/* 156 */       if (params.length >= maxParams && isCompatible(constructor)) {
/* 157 */         if (params.length > maxParams) {
/* 158 */           maxParams = params.length;
/* 159 */           selectedSize = 0;
/*     */         } 
/*     */         
/* 162 */         selected = constructor;
/* 163 */         selectedSize++;
/*     */       } 
/*     */     } 
/*     */     
/* 167 */     if (selectedSize == 0) {
/* 168 */       throw new NoSuchMethodException(LocalizationMessages.INJECTION_ERROR_SUITABLE_CONSTRUCTOR_NOT_FOUND(clazz.getName()));
/*     */     }
/*     */     
/* 171 */     if (selectedSize > 1)
/*     */     {
/* 173 */       Errors.warning(clazz, LocalizationMessages.MULTIPLE_MATCHING_CONSTRUCTORS_FOUND(
/* 174 */             Integer.valueOf(selectedSize), Integer.valueOf(maxParams), clazz.getName(), selected.toGenericString()));
/*     */     }
/*     */     
/* 177 */     return (Constructor)selected;
/*     */   }
/*     */ 
/*     */   
/*     */   private boolean isCompatible(Constructor<?> constructor) {
/* 182 */     if (constructor.getAnnotation(Inject.class) != null)
/*     */     {
/* 184 */       return true;
/*     */     }
/*     */     
/* 187 */     int paramSize = (constructor.getParameterTypes()).length;
/*     */     
/* 189 */     if (paramSize != 0 && ((Set)this.resolverAnnotations.get()).isEmpty()) {
/* 190 */       return false;
/*     */     }
/*     */     
/* 193 */     if (!Modifier.isPublic(constructor.getModifiers()))
/*     */     {
/* 195 */       return (paramSize == 0 && (constructor
/* 196 */         .getDeclaringClass().getModifiers() & 0x7) == constructor
/* 197 */         .getModifiers());
/*     */     }
/*     */     
/* 200 */     for (Annotation[] paramAnnotations : constructor.getParameterAnnotations()) {
/* 201 */       boolean found = false;
/* 202 */       for (Annotation paramAnnotation : paramAnnotations) {
/* 203 */         if (((Set)this.resolverAnnotations.get()).contains(paramAnnotation.annotationType())) {
/* 204 */           found = true;
/*     */           break;
/*     */         } 
/*     */       } 
/* 208 */       if (!found) {
/* 209 */         return false;
/*     */       }
/*     */     } 
/*     */     
/* 213 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> Set<Method> getInitializerMethods(Class<T> clazz) throws MultiException {
/* 218 */     return this.defaultAnalyzer.getInitializerMethods(clazz);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> Set<Field> getFields(Class<T> clazz) throws MultiException {
/* 223 */     return this.defaultAnalyzer.getFields(clazz);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> Method getPostConstructMethod(Class<T> clazz) throws MultiException {
/* 228 */     return this.defaultAnalyzer.getPostConstructMethod(clazz);
/*     */   }
/*     */ 
/*     */   
/*     */   public <T> Method getPreDestroyMethod(Class<T> clazz) throws MultiException {
/* 233 */     return this.defaultAnalyzer.getPreDestroyMethod(clazz);
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\JerseyClassAnalyzer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */