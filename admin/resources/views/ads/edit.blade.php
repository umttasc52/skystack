@extends('layouts.main') 
@section('title', 'Update Ad')
@section('content')
    <!-- push external head elements to head -->
    @push('head')
        <link rel="stylesheet" href="{{ asset('plugins/select2/dist/css/select2.min.css') }}">
    @endpush

    
    <div class="container-fluid">
    	<div class="page-header">
            <div class="row align-items-end">
                <div class="col-lg-8">
                    <div class="page-header-title">
                        <i class="ik ik-edit bg-blue"></i>
                        <div class="d-inline">
                            <h5>Update {{$ad->title}}</h5>
                            <span>{{ __('')}}</span>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <nav class="breadcrumb-container" aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item">
                                <a href="{{url('dashboard')}}"><i class="ik ik-home"></i></a>
                            </li>
                            <li class="breadcrumb-item">
                            </li>
                        </ol>
                    </nav>
                </div>
            </div>
        </div>
        <div class="row">
            <!-- start message area-->
            @include('include.message')
            <!-- end message area-->
            <div class="col-md-12">
                <div class="card ">
                    <div class="card-header">
                        <h3>{{ __('Update Details')}}</h3>
                    </div>
                    <div class="card-body">
                        <form class="forms-sample" method="POST" action="/ads/networks/update">
                        @csrf
                        <input type="hidden" name="id" value="{{$ad->id}}"/>

                            <div class="form-group row">
                            <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('AppId/Sdk Key')}}</label>
                                <div class="col-sm-9">
                                    <input id="name" type="text" class="form-control @error('app_id') is-invalid @enderror" name="app_id" value="{{$ad->app_id}}" placeholder="xxx-xxx" >
                                    <div class="help-block with-errors"></div>
                                </div>
                            </div>

                            @if(Str::contains($ad->tag,'b'))
                                <div class="form-group row">
                                <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('Banner Ad Unit')}}</label>
                                    <div class="col-sm-9">
                                        <input id="name" type="text" class="form-control @error('banner_id') is-invalid @enderror" name="banner_id" value="{{$ad->banner_id}}" placeholder="xxx-xxx" >
                                        <div class="help-block with-errors"></div>
                                    </div>
                                </div>
                            @endif

                            @if(Str::contains($ad->tag,'i'))
                                <div class="form-group row">
                                <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('Interstitial Ad Unit')}}</label>
                                    <div class="col-sm-9">
                                        <input id="name" type="text" class="form-control @error('inter_id') is-invalid @enderror" name="inter_id" 
                                        value="{{$ad->inter_id}}" placeholder="xxx-xxx" >
                                        <div class="help-block with-errors"></div>
                                    </div>
                                </div>
                            @endif

                            @if(Str::contains($ad->tag,'n'))
                                <div class="form-group row">
                                <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('Native Ad Unit')}}</label>
                                    <div class="col-sm-9">
                                        <input id="name" type="text" class="form-control @error('native_id') is-invalid @enderror" name="native_id" 
                                        value="{{$ad->native_id}}" placeholder="xxx-xxx" >
                                        <div class="help-block with-errors"></div>
                                    </div>
                                </div>
                            @endif

                            @if(Str::contains($ad->tag,'r'))
                                <div class="form-group row">
                                <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('Rewarded Ad Unit')}}</label>
                                    <div class="col-sm-9">
                                        <input type="text" class="form-control @error('reward_id') is-invalid @enderror" name="reward_id" 
                                        value="{{$ad->reward_id}}" placeholder="xxx-xxx" >
                                        <div class="help-block with-errors"></div>
                                    </div>
                                </div>
                            @endif

                            <div class="form-group row">
                            <label for="exampleInputUsername2" class="col-sm-3 col-form-label">{{ __('AdNetwork Status')}}</label>
                                <div class="col-sm-9">
                                    <select name="status" class="form-control">
                                        <option value="1" @if($ad->status==1) selected @endif>Active</option>
                                        <option value="0" @if($ad->status==0) selected @endif>Disable</option>
                                    </select>
                                </div>
                            </div>
                        

                            <button type="submit" class="btn btn-primary mr-2">{{ __('Update')}}</button>
                        </form>
                    </div>
                  </div>
        </div>
    </div>
    <!-- push external js -->
    @push('script') 
       <script src="//cdn.ckeditor.com/4.14.1/standard/ckeditor.js"></script>
        <script src="{{ asset('plugins/select2/dist/js/select2.min.js') }}"></script>
         <!--get role wise permissiom ajax script-->
    @endpush
@endsection
