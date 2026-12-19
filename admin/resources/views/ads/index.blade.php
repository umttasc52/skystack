@extends('layouts.main') 
@section('title', 'AdNetwork List ')
@section('content')
    <!-- push external head elements to head -->
    @push('head')
        <link rel="stylesheet" href="{{ asset('plugins/DataTables/datatables.min.css') }}">
    @endpush

    
    <div class="container-fluid">
    	<div class="page-header">
            <div class="row align-items-end">
                <div class="col-lg-8">
                    <div class="page-header-title">
                        <i class="ik ik-users bg-blue"></i>
                        <div class="d-inline">
                            <h5>{{ __('AdNetwork List ')}}</h5>
                            <span>{{ __('AdNetwork')}}</span>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <nav class="breadcrumb-container" aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item">
                                <a href="{{route('dashboard')}}"><i class="ik ik-home"></i></a>
                            </li>
                            <li class="breadcrumb-item">
                                <a href="#">{{ __('adnetwork')}}</a>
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
                <div class="row">
                    @foreach ($networks as $network)
                        <div class="col-4">
                            <div class="card p-2">
                                <div class="card-header p-2"><h6 class="font-weight-bold">{{$network->title}}</h6></div>
                                <div class="card-body">
                                    @php 
                                        $typeLabels = [
                                            'b' => 'Banner Ad',
                                            'i' => 'Interstitial Ad',
                                            'n' => 'Native Ad',
                                            'r' => 'Rewarded Ad',
                                        ];
                                        $tags=explode(',',$network->tag)
                                    @endphp

                                    @foreach ($tags as $code)
                                        @if (isset($typeLabels[$code]))
                                            <span class="badge status-dark text-sm mb-3">
                                                {{ $typeLabels[$code] }}
                                            </span>
                                        @endif
                                    @endforeach                                    
                                    <div class="d-flex justify-content-between">
                                        <div>Status : @if($network->status==1)  <span class="badge badge-success m-1">Active</span>
                                            @else<span class="badge badge-danger m-1">Disabled</span>@endif
                                        </div>
                                        <div class="">
                                            <a href="/ads/networks/edit/{{$network->id}}" class="btn btn-success">Edit</a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    @endforeach
                </div>
            </div>
        </div>
    </div>
     @include('model')
    <!-- push external js -->
    @push('script')
    <script src="{{ asset('plugins/sweetalert/dist/sweetalert.min.js') }}"></script>
    <script src="{{ asset('plugins/DataTables/datatables.min.js') }}"></script>
    <script src="{{ asset('plugins/select2/dist/js/select2.min.js') }}"></script>
    <!--server side users table script-->
    <script src="{{ asset('js/custom.js') }}"></script>
    <script src="{{ asset('js/layouts.js') }}"></script>
    
 
    @endpush
@endsection
