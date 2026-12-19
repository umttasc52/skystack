@extends('layouts.main') 
@section('title', 'Redeem Category')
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
                            <h5>{{ __('Redeem Category')}}</h5>
                            <span>{{ __('Category')}}</span>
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
                                <a href="#">{{ __('Category')}}</a>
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
                <div class="card p-3">
                    <div class="card-header"><h3>
                    <Button class="btn btn-info btn-sm create-cat">{{ __('Add Category')}}</Button>
                    </h3></div>
                    <div class="card-body">
                        <table id="ctr_table" class="table">
                            <thead>
                                <tr>
                                    <th>Sr</th>
                                    <th>{{ __('Thumbnail')}}</th>
                                    <th>{{ __('Title')}}</th>
                                    <th>{{ __('Order BY')}}</th>
                                    <th>{{ __('Status')}}</th>
                                    <th>{{ __('Action')}}</th>
                                </tr>
                            </thead>
                            <tbody>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <div class="modal fade" id="catmodel" tabindex="-1" role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="exampleModalCenterLabel">{{ __('Create Category')}}</h5>
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                </div>
                <div class="modal-body bg-white">
                    <form class="forms-sample" method="POST" action="/payment-options/category/create" enctype="multipart/form-data">
                        @csrf
    
                        <div class="form-group" >
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Title</label>
                            <div class="col-sm-12">
                                <input type="text" name="title" class="form-control" placeholder="Phonpe,UPI" required/>
                            </div>
                        </div>
           
                        <div class="form-group">
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Thumbnail</label>
                            <div class="col-sm-12">
                                <input type="file" name="icon" class="form-control" required/>
                            </div>
                        </div>
                        
                        <div class="form-group">
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Item Order</label>
                            <div class="col-sm-12">
                                <input type="number" name="item_order" class="form-control" placeholder="1,2,3," value="1" required/>
                            </div>
                        </div>
    
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">{{ __('Close')}}</button>
                    <button type="submit" class="btn btn-primary">{{ __('Add')}}</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
    
    <div class="modal fade" id="updateCatmodel" tabindex="-1" role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="exampleModalCenterLabel">{{ __('Update Category')}}</h5>
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                </div>
                <div class="modal-body bg-white">
                    <form class="forms-sample" method="POST" action="/payment-options/category/update" enctype="multipart/form-data">
                        @csrf
                        
                        <input type="hidden" name="id" id="cat_id">
    
                        <div class="form-group" >
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Title</label>
                            <div class="col-sm-12">
                                <input type="text" name="title" id="cat_title" class="form-control" placeholder="Phonpe,UPI" required/>
                            </div>
                        </div>
           
                        <div class="form-group">
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Thumbnail</label>
                            <div class="col-sm-12">
                                <input type="file" name="icon" class="form-control"/>
                            </div>
                        </div>
                        
                        <div class="form-group">
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Item Order</label>
                            <div class="col-sm-12">
                                <input type="number" name="item_order" id="cat_item_order" class="form-control" placeholder="1,2,3," value="1" required/>
                            </div>
                        </div>
                        
                        <div class="form-group">
                            <label for="exampleInputEmail2" class="col-sm-12 col-form-label">Category Status</label>
                            <div class="col-sm-12">
                                <select name="status" id="cat_status" class="form-control" required>
                                    <option value="0">Active</option>
                                    <option value="1">Disabled</option>
                                </select>
                            </div>
                        </div>
    
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">{{ __('Close')}}</button>
                    <button type="submit" class="btn btn-primary">{{ __('Update')}}</button>
                    </form>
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
    
    <script>
    
            
    $("body").on("click",".create-cat",function(){
        $("#catmodel").modal('show');
    });
     
    
    $("body").on("click",".edit-cat",function(){
        var current_object = $(this);
        var id=current_object.attr('data-id');
        
        $.ajax({
            url: '/payment-options/category/edit/'+id,
            type: "GET",

            success: function (data) {
                 $("#updateCatmodel").modal('show');
                 $("#cat_title").val(data['title']);
                 $("#cat_item_order").val(data['item_order']);
                 $("#cat_id").val(data['id']);
                 var selectedUser = data['status'];
                $('#cat_status option[value="'+ selectedUser +'"]').attr("selected", "selected");
                console.log(data);
            },
          });
     
    });
    
   
    $("body").on("click",".remove-cat",function(){
        var current_object = $(this);
        var id = current_object.attr('data-id');
        swal({
                title: "Are you sure?",
                text: "Do you really want to delete this item?",
                icon: "warning",
                buttons: ["Cancel", "Delete Now"],
                dangerMode: true,
            })
        .then((willDelete) => {
            if (willDelete) {
                $.ajax({
                    url: '/payment-options/category/delete/'+id,
                    type: "get",
                    success: function (data) {
                        if(data==1){
                        location.reload();
                        swal({
                            title: "Deleted",
                            text: "item has been deleted !",
                            icon: "success",
                        });
                    }
                    },
                    error: console.log("it did not work"),
                    });
            } else {
                swal("The item is not deleted!");
            }
        });
    });
        
     
     
    $(document).ready(function()
    {
        var searchable = [];
        var selectable = []; 
        
        var dTable = $('#ctr_table').DataTable({
    
            order: [],
            lengthMenu: [[10, 25, 50, 100, -1], [10, 25, 50, 100, "All"]],
            processing: true,
            responsive: false,
            serverSide: true,
            processing: true,
            language: {
              processing: '<i class="ace-icon fa fa-spinner fa-spin orange bigger-500" style="font-size:60px;margin-top:50px;"></i>'
            },
            scroller: {
                loadingIndicator: false
            },
            pagingType: "full_numbers",
            dom: "<'row'<'col-sm-2'l><'col-sm-7 text-center'B><'col-sm-3'f>>tipr",
            ajax: {
                url: '/payment-options/category/cat-list',
                type: "get"
            },
            columns: [
                {data:'DT_RowIndex',    name: 'DT_RowIndex', "searchable": false},
                {data:'image',          name: 'image', "searchable": false},
                {data:'title',          name: 'title', "searchable": true},
                {data:'item_order',     name: 'item_order', "searchable": false}, // add column name
                {data:'status',         name: 'status', "searchable": false}, // add column name
                {data:'action',         name: 'action', "searchable": false}
    
            ],
            buttons: [
                {
                    extend: 'copy',
                    className: 'btn-sm btn-info',
                    title: 'Website',
                    header: false,
                    footer: true,
                    exportOptions: {
                        // columns: ':visible'
                    }
                },
                {
                    extend: 'csv',
                    className: 'btn-sm btn-success',
                    title: 'Website',
                    header: false,
                    footer: true,
                    exportOptions: {
                        // columns: ':visible'
                    }
                },
                {
                    extend: 'excel',
                    className: 'btn-sm btn-warning',
                    title: 'Website',
                    header: false,
                    footer: true,
                    exportOptions: {
                        // columns: ':visible',
                    }
                },
                {
                    extend: 'pdf',
                    className: 'btn-sm btn-primary',
                    title: 'Website',
                    pageSize: 'A2',
                    header: false,
                    footer: true,
                    exportOptions: {
                        // columns: ':visible'
                    }
                },
                {
                    extend: 'print',
                    className: 'btn-sm btn-default',
                    title: 'Website',
                    // orientation:'landscape',
                    pageSize: 'A2',
                    header: true,
                    footer: false,
                    orientation: 'landscape',
                    exportOptions: {
                        // columns: ':visible',
                        stripHtml: false
                    }
                }
            ]
        });
    });
    
    </script>

    @endpush
@endsection
